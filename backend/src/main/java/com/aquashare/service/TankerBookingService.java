package com.aquashare.service;

import com.aquashare.algorithm.EmergencyPriorityService;
import com.aquashare.algorithm.TankerAllocationService;
import com.aquashare.dto.request.BookingRequests.*;
import com.aquashare.dto.response.BookingResponses.*;
import com.aquashare.entity.*;
import com.aquashare.enums.*;
import com.aquashare.exception.*;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class TankerBookingService {

    private final TankerBookingRepository bookingRepository;
    private final BookingStatusHistoryRepository historyRepository;
    private final TankerSupplierRepository supplierRepository;
    private final TankerRepository tankerRepository;
    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final ApartmentResidentRepository residentRepository;
    private final FeedbackRepository feedbackRepository;
    private final DeliveryVerificationRepository verificationRepository;
    private final AccessControlService accessControlService;
    private final EmergencyPriorityService priorityService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    public TankerBookingService(TankerBookingRepository bookingRepository,
                                BookingStatusHistoryRepository historyRepository,
                                TankerSupplierRepository supplierRepository,
                                TankerRepository tankerRepository,
                                DriverRepository driverRepository,
                                UserRepository userRepository,
                                ApartmentRepository apartmentRepository,
                                ApartmentResidentRepository residentRepository,
                                FeedbackRepository feedbackRepository,
                                DeliveryVerificationRepository verificationRepository,
                                AccessControlService accessControlService,
                                EmergencyPriorityService priorityService,
                                NotificationService notificationService,
                                AuditService auditService,
                                SecurityUtils securityUtils) {
        this.bookingRepository = bookingRepository;
        this.historyRepository = historyRepository;
        this.supplierRepository = supplierRepository;
        this.tankerRepository = tankerRepository;
        this.driverRepository = driverRepository;
        this.userRepository = userRepository;
        this.apartmentRepository = apartmentRepository;
        this.residentRepository = residentRepository;
        this.feedbackRepository = feedbackRepository;
        this.verificationRepository = verificationRepository;
        this.accessControlService = accessControlService;
        this.priorityService = priorityService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public BookingDto createBooking(CreateBookingRequest req, BookingPriority priority) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(req.apartmentId());

        if (priority == BookingPriority.EMERGENCY) {
            List<TankerBooking> existingEmergencies = bookingRepository.findByApartmentIdAndPriorityAndStatusIn(
                    apt.getId(), BookingPriority.EMERGENCY,
                    List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED));
            if (!existingEmergencies.isEmpty()) {
                throw new ConflictException("An active emergency booking already exists for this apartment to prevent duplicate priority manipulation");
            }
        }

        TankerSupplier supplier = supplierRepository.findById(req.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (supplier.getApprovalStatus() != ApprovalStatus.APPROVED || !supplier.isAvailable()) {
            throw new BadRequestException("Selected supplier is not approved or currently unavailable");
        }

        // Pessimistic write lock on tanker prevents concurrent double-booking for overlapping slots
        Tanker tanker = tankerRepository.findByIdWithLock(req.tankerId())
                .orElseThrow(() -> new ResourceNotFoundException("Tanker not found"));
        if (!tanker.getSupplier().getId().equals(supplier.getId())) {
            throw new BadRequestException("Selected tanker does not belong to the chosen supplier");
        }
        if (tanker.isUnderMaintenance() || !"AVAILABLE".equalsIgnoreCase(tanker.getStatus())) {
            throw new ConflictException("Selected tanker is unavailable or under maintenance");
        }
        if (tanker.getCapacityLitres() < req.requestedQuantityLitres()) {
            throw new BadRequestException("Tanker capacity (" + tanker.getCapacityLitres() + "L) is smaller than requested quantity");
        }

        Instant windowStart = req.scheduledDeliveryTime().minus(2, ChronoUnit.HOURS);
        Instant windowEnd = req.scheduledDeliveryTime().plus(2, ChronoUnit.HOURS);
        if (bookingRepository.existsConflictingBooking(tanker.getId(), TankerAllocationService.ACTIVE_SLOT_STATUSES, windowStart, windowEnd)) {
            throw new ConflictException("Selected tanker is already booked for an overlapping delivery window");
        }

        User requester = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Requester not found"));

        BigDecimal totalPrice = tanker.getPricePerTrip();
        if (priority == BookingPriority.EMERGENCY) {
            BigDecimal multiplier = BigDecimal.ONE.add(
                    supplier.getEmergencySurchargePct().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            totalPrice = totalPrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal score = priorityService.calculatePriorityScore(apt, priority, Instant.now());

        TankerBooking booking = new TankerBooking();
        booking.setBookingCode("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setApartment(apt);
        booking.setSupplier(supplier);
        booking.setTanker(tanker);
        booking.setRequestedBy(requester);
        booking.setRequestedQuantityLitres(req.requestedQuantityLitres());
        booking.setTotalPrice(totalPrice);
        booking.setPriority(priority);
        booking.setPriorityScore(score);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        booking.setScheduledDeliveryTime(req.scheduledDeliveryTime());
        booking.setDeliveryAddress(apt.getAddress());
        booking.setContactPhone(requester.getMobileNumber());
        booking.setNotes(req.notes());
        booking = bookingRepository.save(booking);

        recordStatusHistory(booking, null, BookingStatus.PENDING, requester, "Booking created (" + priority + ")");

        notificationService.createAndSend(supplier.getUser().getId(), apt,
                priority == BookingPriority.EMERGENCY ? "New Emergency Tanker Request" : "New Tanker Booking Request",
                apt.getName() + " requested " + req.requestedQuantityLitres() + " L (" + booking.getBookingCode() + ")",
                "BOOKING_CREATED", priority == BookingPriority.EMERGENCY ? "CRITICAL" : "INFO", null);

        auditService.log(requester.getId(), requester.getEmail(), "BOOKING_CREATED", "TankerBooking",
                booking.getId().toString(), booking.getBookingCode() + " priority=" + priority);

        return toDto(booking);
    }

    @Transactional(readOnly = true)
    public Page<BookingDto> getBookings(Long apartmentId, Pageable pageable) {
        if (securityUtils.hasRole(RoleName.ADMIN.name())) {
            return bookingRepository.findAll(pageable).map(this::toDto);
        }
        if (securityUtils.hasRole(RoleName.TANKER_SUPPLIER.name())) {
            TankerSupplier sup = accessControlService.requireCurrentSupplier();
            return bookingRepository.findBySupplierIdOrderByPriorityScoreDescCreatedAtDesc(sup.getId(), pageable).map(this::toDto);
        }
        if (apartmentId != null) {
            accessControlService.requireApartmentMemberOrAdmin(apartmentId);
            return bookingRepository.findByApartmentIdOrderByCreatedAtDesc(apartmentId, pageable).map(this::toDto);
        }
        Long userId = securityUtils.getCurrentUserId();
        List<Apartment> managed = apartmentRepository.findByManagerId(userId);
        if (!managed.isEmpty()) {
            return bookingRepository.findByApartmentIdOrderByCreatedAtDesc(managed.get(0).getId(), pageable).map(this::toDto);
        }
        var resOpt = residentRepository.findByUserId(userId);
        if (resOpt.isPresent()) {
            return bookingRepository.findByApartmentIdOrderByCreatedAtDesc(resOpt.get().getApartment().getId(), pageable).map(this::toDto);
        }
        return Page.empty(pageable);
    }

    @Transactional(readOnly = true)
    public BookingDto getBooking(Long bookingId) {
        TankerBooking booking = bookingRepository.findWithDetailsById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        enforceBookingReadAccess(booking);
        return toDto(booking);
    }

    @Transactional
    public BookingDto updateStatus(Long bookingId, UpdateBookingStatusRequest req) {
        TankerBooking booking = bookingRepository.findByIdWithLock(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        User actor = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BookingStatus current = booking.getStatus();
        BookingStatus target = req.status();

        if (!current.canTransitionTo(target)) {
            throw new BadRequestException("Invalid booking status transition from " + current + " to " + target);
        }

        // Enforce role-specific transition permissions
        if (target == BookingStatus.ACCEPTED || target == BookingStatus.REJECTED) {
            TankerSupplier sup = accessControlService.requireCurrentSupplier();
            if (!booking.getSupplier().getId().equals(sup.getId())) {
                throw new ForbiddenException("Cannot update another supplier's booking");
            }
        } else if (target == BookingStatus.DISPATCHED || target == BookingStatus.IN_TRANSIT
                || target == BookingStatus.ARRIVED || target == BookingStatus.DELIVERY_FAILED) {
            if (securityUtils.hasRole(RoleName.DRIVER.name())) {
                Driver driver = accessControlService.requireCurrentDriver();
                if (booking.getDriver() == null || !booking.getDriver().getId().equals(driver.getId())) {
                    throw new ForbiddenException("Booking is not assigned to you");
                }
            } else if (securityUtils.hasRole(RoleName.TANKER_SUPPLIER.name())) {
                TankerSupplier sup = accessControlService.requireCurrentSupplier();
                if (!booking.getSupplier().getId().equals(sup.getId())) {
                    throw new ForbiddenException("Cannot update another supplier's booking");
                }
            } else if (!securityUtils.hasRole(RoleName.ADMIN.name())) {
                throw new ForbiddenException("Insufficient permissions for delivery status transition");
            }
        } else if (target == BookingStatus.DELIVERED) {
            throw new BadRequestException("DELIVERED status must be completed via OTP delivery verification");
        }

        booking.setStatus(target);
        if (target == BookingStatus.DISPATCHED) booking.setDispatchedAt(Instant.now());
        if (target == BookingStatus.ARRIVED) booking.setArrivedAt(Instant.now());
        if (target == BookingStatus.REJECTED) booking.setCancellationReason(req.remarks());

        booking = bookingRepository.save(booking);
        recordStatusHistory(booking, current, target, actor, req.remarks());

        notificationService.createAndSend(booking.getApartment().getManager().getId(), booking.getApartment(),
                "Booking " + booking.getBookingCode() + ": " + target,
                "Your tanker booking status is now " + target + (req.remarks() != null ? " (" + req.remarks() + ")" : ""),
                "BOOKING_STATUS", target == BookingStatus.REJECTED ? "WARNING" : "INFO", null);

        return toDto(booking);
    }

    @Transactional
    public BookingDto assignDriver(Long bookingId, AssignDriverRequest req) {
        TankerSupplier sup = accessControlService.requireCurrentSupplier();
        TankerBooking booking = bookingRepository.findByIdWithLock(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getSupplier().getId().equals(sup.getId())) {
            throw new ForbiddenException("Cannot assign driver to another supplier's booking");
        }
        if (!booking.getStatus().canTransitionTo(BookingStatus.DRIVER_ASSIGNED)) {
            throw new BadRequestException("Booking must be ACCEPTED before assigning a driver (current: " + booking.getStatus() + ")");
        }

        Driver driver = driverRepository.findById(req.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        if (!driver.getSupplier().getId().equals(sup.getId())) {
            throw new ForbiddenException("Driver does not belong to your supplier company");
        }

        User actor = userRepository.findById(securityUtils.getCurrentUserId()).orElse(null);
        BookingStatus prev = booking.getStatus();
        booking.setDriver(driver);
        booking.setStatus(BookingStatus.DRIVER_ASSIGNED);
        booking = bookingRepository.save(booking);

        recordStatusHistory(booking, prev, BookingStatus.DRIVER_ASSIGNED, actor,
                "Assigned driver: " + driver.getUser().getFullName());

        notificationService.createAndSend(driver.getUser().getId(), booking.getApartment(),
                "New Delivery Assigned: " + booking.getBookingCode(),
                "Deliver " + booking.getRequestedQuantityLitres() + "L to " + booking.getApartment().getName(),
                "DRIVER_ASSIGNED", "INFO", null);
        notificationService.createAndSend(booking.getApartment().getManager().getId(), booking.getApartment(),
                "Driver Assigned: " + booking.getBookingCode(),
                driver.getUser().getFullName() + " (" + driver.getUser().getMobileNumber() + ") assigned.",
                "DRIVER_ASSIGNED", "INFO", null);

        return toDto(booking);
    }

    @Transactional
    public BookingDto cancelBooking(Long bookingId, CancelBookingRequest req) {
        TankerBooking booking = bookingRepository.findByIdWithLock(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        accessControlService.requireApartmentManagerOrAdmin(booking.getApartment().getId());

        if (!booking.getStatus().canTransitionTo(BookingStatus.CANCELLED)) {
            throw new BadRequestException("Booking cannot be cancelled in status: " + booking.getStatus());
        }

        User actor = userRepository.findById(securityUtils.getCurrentUserId()).orElse(null);
        BookingStatus prev = booking.getStatus();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(req.reason());
        booking = bookingRepository.save(booking);

        recordStatusHistory(booking, prev, BookingStatus.CANCELLED, actor, "Cancelled: " + req.reason());
        notificationService.createAndSend(booking.getSupplier().getUser().getId(), booking.getApartment(),
                "Booking Cancelled: " + booking.getBookingCode(),
                "Cancelled by apartment manager: " + req.reason(),
                "BOOKING_CANCELLED", "WARNING", null);
        return toDto(booking);
    }

    @Transactional
    public void submitFeedback(SubmitFeedbackRequest req) {
        TankerBooking booking = bookingRepository.findById(req.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        accessControlService.requireApartmentManagerOrAdmin(booking.getApartment().getId());

        if (booking.getStatus() != BookingStatus.DELIVERED) {
            throw new BadRequestException("Feedback can only be submitted after delivery is completed");
        }
        if (feedbackRepository.existsByBookingId(booking.getId())) {
            throw new ConflictException("Feedback already submitted for this booking");
        }

        User submitter = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Feedback fb = new Feedback();
        fb.setBooking(booking);
        fb.setApartment(booking.getApartment());
        fb.setSupplier(booking.getSupplier());
        fb.setSubmittedBy(submitter);
        fb.setRating(req.rating());
        fb.setComments(req.comments());
        feedbackRepository.save(fb);

        // Update supplier rolling rating
        TankerSupplier sup = booking.getSupplier();
        int oldCount = sup.getTotalRatings();
        BigDecimal totalPoints = sup.getRating().multiply(BigDecimal.valueOf(oldCount)).add(BigDecimal.valueOf(req.rating()));
        int newCount = oldCount + 1;
        sup.setTotalRatings(newCount);
        sup.setRating(totalPoints.divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP));
        supplierRepository.save(sup);
    }

    public void recordStatusHistory(TankerBooking booking, BookingStatus prev, BookingStatus next, User actor, String remarks) {
        BookingStatusHistory h = new BookingStatusHistory();
        h.setBooking(booking);
        h.setPreviousStatus(prev);
        h.setNewStatus(next);
        h.setChangedBy(actor);
        h.setRemarks(remarks);
        historyRepository.save(h);
    }

    private void enforceBookingReadAccess(TankerBooking b) {
        if (securityUtils.hasRole(RoleName.ADMIN.name())) return;
        if (securityUtils.hasRole(RoleName.TANKER_SUPPLIER.name())) {
            TankerSupplier sup = accessControlService.requireCurrentSupplier();
            if (!b.getSupplier().getId().equals(sup.getId())) {
                throw new ForbiddenException("Access denied to another supplier's booking");
            }
            return;
        }
        if (securityUtils.hasRole(RoleName.DRIVER.name())) {
            Driver drv = accessControlService.requireCurrentDriver();
            if (b.getDriver() == null || !b.getDriver().getId().equals(drv.getId())) {
                throw new ForbiddenException("Access denied to unassigned booking");
            }
            return;
        }
        accessControlService.requireApartmentMemberOrAdmin(b.getApartment().getId());
    }

    public BookingDto toDto(TankerBooking b) {
        List<BookingStatusHistoryDto> history = historyRepository.findByBookingIdOrderByChangedAtAsc(b.getId())
                .stream()
                .map(h -> new BookingStatusHistoryDto(
                        h.getId(), h.getPreviousStatus(), h.getNewStatus(),
                        h.getChangedBy() != null ? h.getChangedBy().getFullName() : "System",
                        h.getRemarks(), h.getChangedAt()))
                .toList();

        var dvOpt = verificationRepository.findByBookingId(b.getId());
        boolean otpGenerated = dvOpt.isPresent();
        boolean otpVerified = dvOpt.map(DeliveryVerification::isVerified).orElse(false);
        String receiptNumber = dvOpt.map(DeliveryVerification::getReceiptNumber).orElse(null);

        return new BookingDto(
                b.getId(),
                b.getBookingCode(),
                b.getApartment().getId(),
                b.getApartment().getName(),
                b.getSupplier().getId(),
                b.getSupplier().getBusinessName(),
                b.getTanker() != null ? b.getTanker().getId() : null,
                b.getTanker() != null ? b.getTanker().getRegistrationNumber() : null,
                b.getDriver() != null ? b.getDriver().getId() : null,
                b.getDriver() != null ? b.getDriver().getUser().getFullName() : null,
                b.getDriver() != null ? b.getDriver().getUser().getMobileNumber() : null,
                b.getDriver() != null ? b.getDriver().getCurrentLatitude() : null,
                b.getDriver() != null ? b.getDriver().getCurrentLongitude() : null,
                b.getDriver() != null ? b.getDriver().getLocationSource() : null,
                b.getRequestedQuantityLitres(),
                b.getActualDeliveredLitres(),
                b.getTotalPrice(),
                b.getPriority(),
                b.getPriorityScore(),
                b.getStatus(),
                b.getPaymentStatus(),
                b.getScheduledDeliveryTime(),
                b.getDispatchedAt(),
                b.getArrivedAt(),
                b.getDeliveredAt(),
                b.getDeliveryAddress(),
                b.getContactPhone(),
                b.getNotes(),
                b.getCancellationReason(),
                otpGenerated,
                otpVerified,
                receiptNumber,
                history,
                b.getCreatedAt()
        );
    }
}
