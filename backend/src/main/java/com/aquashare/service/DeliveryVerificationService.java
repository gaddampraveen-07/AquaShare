package com.aquashare.service;

import com.aquashare.dto.request.BookingRequests.VerifyOtpRequest;
import com.aquashare.dto.response.BookingResponses.DeliveryVerificationResultDto;
import com.aquashare.dto.response.BookingResponses.OtpGenerationDto;
import com.aquashare.entity.*;
import com.aquashare.enums.*;
import com.aquashare.exception.*;
import com.aquashare.repository.*;
import com.aquashare.security.JwtTokenProvider;
import com.aquashare.security.RateLimitService;
import com.aquashare.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class DeliveryVerificationService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int OTP_EXPIRY_MINUTES = 10;

    private final TankerBookingRepository bookingRepository;
    private final DeliveryVerificationRepository verificationRepository;
    private final WaterTankRepository waterTankRepository;
    private final WaterLevelReadingRepository readingRepository;
    private final ExpenseRepository expenseRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final TankerBookingService bookingService;
    private final WaterPredictionService predictionService;
    private final NotificationService notificationService;
    private final PaymentGateway paymentGateway;
    private final RateLimitService rateLimitService;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    public DeliveryVerificationService(TankerBookingRepository bookingRepository,
                                       DeliveryVerificationRepository verificationRepository,
                                       WaterTankRepository waterTankRepository,
                                       WaterLevelReadingRepository readingRepository,
                                       ExpenseRepository expenseRepository,
                                       PaymentRepository paymentRepository,
                                       UserRepository userRepository,
                                       AccessControlService accessControlService,
                                       TankerBookingService bookingService,
                                       WaterPredictionService predictionService,
                                       NotificationService notificationService,
                                       PaymentGateway paymentGateway,
                                       RateLimitService rateLimitService,
                                       AuditService auditService,
                                       SecurityUtils securityUtils) {
        this.bookingRepository = bookingRepository;
        this.verificationRepository = verificationRepository;
        this.waterTankRepository = waterTankRepository;
        this.readingRepository = readingRepository;
        this.expenseRepository = expenseRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.bookingService = bookingService;
        this.predictionService = predictionService;
        this.notificationService = notificationService;
        this.paymentGateway = paymentGateway;
        this.rateLimitService = rateLimitService;
        this.auditService = auditService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public OtpGenerationDto generateOtp(Long bookingId) {
        TankerBooking booking = bookingRepository.findByIdWithLock(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        enforceOtpGeneratePermission(booking);

        if (booking.getStatus() == BookingStatus.DELIVERED) {
            throw new ConflictException("Booking has already been delivered and verified");
        }
        if (booking.getStatus() != BookingStatus.ARRIVED && booking.getStatus() != BookingStatus.IN_TRANSIT) {
            throw new BadRequestException("OTP can only be generated once the tanker is IN_TRANSIT or ARRIVED");
        }

        String rawOtp = String.format("%06d", 100000 + SECURE_RANDOM.nextInt(900000));
        Instant expiresAt = Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES);

        DeliveryVerification dv = verificationRepository.findByBookingId(bookingId)
                .orElseGet(DeliveryVerification::new);
        if (dv.isVerified()) {
            throw new ConflictException("Delivery has already been verified");
        }
        dv.setBooking(booking);
        dv.setOtpHash(JwtTokenProvider.sha256(rawOtp));
        dv.setOtpExpiresAt(expiresAt);
        dv.setAttempts(0);
        dv.setVerified(false);
        verificationRepository.save(dv);

        // Deliver OTP to the authenticated Apartment Manager via real-time notification
        notificationService.createAndSend(
                booking.getApartment().getManager().getId(),
                booking.getApartment(),
                "Delivery Verification OTP: " + booking.getBookingCode(),
                "Your 6-digit delivery confirmation OTP is " + rawOtp + " (valid for 10 minutes). Share this with the driver only upon inspecting water quantity.",
                "DELIVERY_OTP", "INFO", null);

        boolean callerIsManagerOrAdmin = securityUtils.hasRole(RoleName.APARTMENT_MANAGER.name())
                || securityUtils.hasRole(RoleName.ADMIN.name());

        return new OtpGenerationDto(
                booking.getId(),
                booking.getBookingCode(),
                callerIsManagerOrAdmin ? rawOtp : null,
                expiresAt,
                callerIsManagerOrAdmin
                        ? "OTP generated and sent to Apartment Manager"
                        : "OTP generated and delivered to the Apartment Manager's authenticated dashboard"
        );
    }

    @Transactional
    public DeliveryVerificationResultDto verifyOtp(Long bookingId, VerifyOtpRequest req) {
        rateLimitService.checkLimit("otp_verify_" + bookingId, 10, 300);

        TankerBooking booking = bookingRepository.findByIdWithLock(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        enforceOtpVerifyPermission(booking);

        if (booking.getStatus() == BookingStatus.DELIVERED) {
            throw new ConflictException("Delivery already confirmed; repeated verification is not allowed");
        }

        DeliveryVerification dv = verificationRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BadRequestException("No OTP has been generated for this delivery yet"));

        if (dv.isVerified()) {
            throw new ConflictException("OTP has already been used for this booking");
        }
        if (dv.getAttempts() >= dv.getMaxAttempts()) {
            throw new RateLimitExceededException("Maximum OTP verification attempts exceeded. Generate a new OTP.");
        }
        if (dv.getOtpExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("OTP has expired. Please request a new OTP.");
        }

        String submittedHash = JwtTokenProvider.sha256(req.otp().trim());
        if (!submittedHash.equals(dv.getOtpHash())) {
            dv.setAttempts(dv.getAttempts() + 1);
            verificationRepository.save(dv);
            throw new BadRequestException("Invalid OTP. Remaining attempts: " + (dv.getMaxAttempts() - dv.getAttempts()));
        }

        // Check tank headroom before applying inventory update
        List<WaterTank> tanks = waterTankRepository.findByApartmentId(booking.getApartment().getId());
        BigDecimal totalHeadroom = tanks.stream()
                .filter(t -> !t.isUnderMaintenance())
                .map(t -> t.getCapacityLitres().subtract(t.getCurrentLevelLitres()).max(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int deliveredLitres = req.actualDeliveredLitres();
        if (BigDecimal.valueOf(deliveredLitres).compareTo(totalHeadroom) > 0
                && !StringUtils.hasText(req.discrepancyNotes())) {
            throw new BadRequestException("Actual delivered quantity (" + deliveredLitres
                    + " L) exceeds available tank capacity headroom (" + totalHeadroom
                    + " L). Please provide discrepancyNotes to document overflow/allocation.");
        }

        User verifier = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Verifier not found"));

        Instant now = Instant.now();
        String receiptNo = "RCPT-" + booking.getBookingCode() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        dv.setVerified(true);
        dv.setVerifiedAt(now);
        dv.setVerifiedBy(verifier);
        dv.setActualDeliveredLitres(deliveredLitres);
        dv.setDiscrepancyNotes(req.discrepancyNotes());
        dv.setProofReference(req.proofReference());
        dv.setReceiptNumber(receiptNo);
        verificationRepository.save(dv);

        BookingStatus prevStatus = booking.getStatus();
        booking.setStatus(BookingStatus.DELIVERED);
        booking.setActualDeliveredLitres(deliveredLitres);
        booking.setDeliveredAt(now);
        booking.setPaymentStatus(PaymentStatus.PAID);
        bookingRepository.save(booking);
        bookingService.recordStatusHistory(booking, prevStatus, BookingStatus.DELIVERED, verifier,
                "OTP verified; delivered " + deliveredLitres + "L; receipt " + receiptNo);

        // Distribute delivered litres across active tanks without exceeding capacity
        BigDecimal remainingToFill = BigDecimal.valueOf(deliveredLitres);
        BigDecimal updatedTotalWater = BigDecimal.ZERO;
        for (WaterTank tank : tanks) {
            if (!tank.isUnderMaintenance() && remainingToFill.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal headroom = tank.getCapacityLitres().subtract(tank.getCurrentLevelLitres()).max(BigDecimal.ZERO);
                BigDecimal added = remainingToFill.min(headroom);
                if (added.compareTo(BigDecimal.ZERO) > 0) {
                    tank.setCurrentLevelLitres(tank.getCurrentLevelLitres().add(added));
                    tank.setLastReadingAt(now);
                    waterTankRepository.save(tank);

                    WaterLevelReading reading = new WaterLevelReading();
                    reading.setTank(tank);
                    reading.setApartment(booking.getApartment());
                    reading.setLevelLitres(tank.getCurrentLevelLitres());
                    reading.setTankerSupplyLitres(added);
                    reading.setSourceType("TANKER_DELIVERY");
                    reading.setNotes("Verified delivery " + booking.getBookingCode() + " (" + receiptNo + ")");
                    reading.setRecordedBy(verifier);
                    reading.setRecordedAt(now);
                    readingRepository.save(reading);

                    remainingToFill = remainingToFill.subtract(added);
                }
            }
            updatedTotalWater = updatedTotalWater.add(tank.getCurrentLevelLitres());
        }

        // Idempotent Payment & Expense generation
        String expenseCode = "EXP-" + booking.getBookingCode();
        if (!expenseRepository.existsByBookingId(booking.getId())) {
            PaymentGateway.PaymentGatewayResult payRes = paymentGateway.processPayment(
                    booking.getApartment().getId(), booking.getId(), booking.getTotalPrice(), "SIMULATED_UPI");

            Payment payment = new Payment();
            payment.setApartment(booking.getApartment());
            payment.setBooking(booking);
            payment.setAmount(booking.getTotalPrice());
            payment.setPaymentMethod("SIMULATED_UPI");
            payment.setPaymentProvider(payRes.provider());
            payment.setPaymentStatus(payRes.success() ? PaymentStatus.PAID : PaymentStatus.FAILED);
            payment.setTransactionReference(payRes.transactionReference());
            payment.setSimulated(payRes.simulated());
            payment.setPaidAt(now);
            payment = paymentRepository.save(payment);

            Expense expense = new Expense();
            expense.setExpenseCode(expenseCode);
            expense.setApartment(booking.getApartment());
            expense.setBooking(booking);
            expense.setPayment(payment);
            expense.setCategory(booking.getPriority() == BookingPriority.EMERGENCY
                    ? ExpenseCategory.EMERGENCY_TANKER : ExpenseCategory.REGULAR_TANKER);
            expense.setDescription(deliveredLitres + "L delivery by " + booking.getSupplier().getBusinessName()
                    + " (" + booking.getBookingCode() + ")");
            expense.setAmount(booking.getTotalPrice());
            expense.setPaymentMethod("SIMULATED_UPI");
            expense.setPaymentStatus(PaymentStatus.PAID);
            expense.setTransactionReference(payRes.transactionReference());
            expense.setExpenseDate(now);
            expense.setCreatedBy(verifier);
            expenseRepository.save(expense);
        }

        // Recalculate prediction after inventory refill
        predictionService.calculateAndSavePrediction(booking.getApartment().getId(), false);

        notificationService.createAndSend(booking.getApartment().getManager().getId(), booking.getApartment(),
                "Delivery Completed: " + booking.getBookingCode(),
                deliveredLitres + " L verified and added to tank inventory. Receipt: " + receiptNo,
                "DELIVERY_COMPLETED", "INFO", null);
        notificationService.createAndSend(booking.getSupplier().getUser().getId(), booking.getApartment(),
                "Delivery Verified: " + booking.getBookingCode(),
                "Delivered " + deliveredLitres + " L to " + booking.getApartment().getName() + ". Receipt: " + receiptNo,
                "DELIVERY_COMPLETED", "INFO", null);

        auditService.log(verifier.getId(), verifier.getEmail(), "DELIVERY_VERIFIED", "TankerBooking",
                booking.getId().toString(), "Delivered=" + deliveredLitres + "L, Receipt=" + receiptNo);

        return new DeliveryVerificationResultDto(
                booking.getId(), booking.getBookingCode(), booking.getStatus(),
                deliveredLitres, receiptNo, expenseCode, updatedTotalWater,
                req.discrepancyNotes(), now);
    }

    private void enforceOtpGeneratePermission(TankerBooking booking) {
        if (securityUtils.hasRole(RoleName.ADMIN.name())) return;
        if (securityUtils.hasRole(RoleName.DRIVER.name())) {
            Driver drv = accessControlService.requireCurrentDriver();
            if (booking.getDriver() != null && booking.getDriver().getId().equals(drv.getId())) return;
        }
        if (securityUtils.hasRole(RoleName.TANKER_SUPPLIER.name())) {
            TankerSupplier sup = accessControlService.requireCurrentSupplier();
            if (booking.getSupplier().getId().equals(sup.getId())) return;
        }
        if (securityUtils.hasRole(RoleName.APARTMENT_MANAGER.name())) {
            accessControlService.requireApartmentManagerOrAdmin(booking.getApartment().getId());
            return;
        }
        throw new ForbiddenException("Not authorized to generate OTP for this delivery");
    }

    private void enforceOtpVerifyPermission(TankerBooking booking) {
        if (securityUtils.hasRole(RoleName.ADMIN.name())) return;
        if (securityUtils.hasRole(RoleName.DRIVER.name())) {
            Driver drv = accessControlService.requireCurrentDriver();
            if (booking.getDriver() != null && booking.getDriver().getId().equals(drv.getId())) return;
        }
        if (securityUtils.hasRole(RoleName.TANKER_SUPPLIER.name())) {
            TankerSupplier sup = accessControlService.requireCurrentSupplier();
            if (booking.getSupplier().getId().equals(sup.getId())) return;
        }
        throw new ForbiddenException("Only the assigned driver, supplier, or admin can submit OTP verification");
    }
}
