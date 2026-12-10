package com.aquashare.service;

import com.aquashare.dto.request.SharedOrderRequests.*;
import com.aquashare.dto.response.SharedOrderResponses.*;
import com.aquashare.entity.*;
import com.aquashare.enums.*;
import com.aquashare.exception.*;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import com.aquashare.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class SharedOrderService {

    private static final int MAX_TANKER_CAPACITY_LITRES = 20000;

    private final SharedOrderRepository sharedOrderRepository;
    private final SharedOrderParticipantRepository participantRepository;
    private final SharedOrderDeliveryRepository deliveryRepository;
    private final ApartmentRepository apartmentRepository;
    private final TankerSupplierRepository supplierRepository;
    private final TankerRepository tankerRepository;
    private final TankerBookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    public SharedOrderService(SharedOrderRepository sharedOrderRepository,
                              SharedOrderParticipantRepository participantRepository,
                              SharedOrderDeliveryRepository deliveryRepository,
                              ApartmentRepository apartmentRepository,
                              TankerSupplierRepository supplierRepository,
                              TankerRepository tankerRepository,
                              TankerBookingRepository bookingRepository,
                              UserRepository userRepository,
                              AccessControlService accessControlService,
                              NotificationService notificationService,
                              SecurityUtils securityUtils) {
        this.sharedOrderRepository = sharedOrderRepository;
        this.participantRepository = participantRepository;
        this.deliveryRepository = deliveryRepository;
        this.apartmentRepository = apartmentRepository;
        this.supplierRepository = supplierRepository;
        this.tankerRepository = tankerRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.notificationService = notificationService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public SharedOrderDto createSharedOrder(CreateSharedOrderRequest req) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(req.apartmentId());
        if (req.requestedLitres() > MAX_TANKER_CAPACITY_LITRES) {
            throw new BadRequestException("Requested quantity exceeds maximum shared tanker capacity (20,000 L)");
        }

        SharedOrder order = new SharedOrder();
        order.setOrderCode("SO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setInitiatorApartment(apt);
        order.setScheduledDeliveryTime(req.scheduledDeliveryTime());
        order.setExpiresAt(req.expiresAt() != null ? req.expiresAt() : Instant.now().plus(6, ChronoUnit.HOURS));
        order.setStatus(SharedOrderStatus.OPEN);
        order.setTotalRequestedLitres(req.requestedLitres());
        order.setRecommendedCapacityLitres(selectCapacityTier(req.requestedLitres()));
        order.setEstimatedTotalCost(estimateTankerCost(order.getRecommendedCapacityLitres()));
        order.setIndividualSoloCostSum(estimateSoloCost(req.requestedLitres()));
        order = sharedOrderRepository.save(order);

        SharedOrderParticipant initiatorPart = new SharedOrderParticipant();
        initiatorPart.setSharedOrder(order);
        initiatorPart.setApartment(apt);
        initiatorPart.setRequestedLitres(req.requestedLitres());
        initiatorPart.setCalculatedCost(order.getEstimatedTotalCost());
        initiatorPart.setEstimatedSavings(BigDecimal.ZERO);
        initiatorPart.setConfirmed(false);
        initiatorPart.setStatus("JOINED");
        order.getParticipants().add(initiatorPart);
        participantRepository.save(initiatorPart);

        recalculateCosts(order);
        sharedOrderRepository.save(order);

        // Notify nearby apartments about shared tanker opportunity
        List<Apartment> allApartments = apartmentRepository.findAll();
        for (Apartment nearby : allApartments) {
            if (!nearby.getId().equals(apt.getId())) {
                double dist = GeoUtils.haversineKm(apt.getLatitude().doubleValue(), apt.getLongitude().doubleValue(),
                        nearby.getLatitude().doubleValue(), nearby.getLongitude().doubleValue());
                if (dist <= 12.0) {
                    notificationService.createAndSend(nearby.getManager().getId(), nearby,
                            "Shared Tanker Invitation: " + order.getOrderCode(),
                            apt.getName() + " (" + dist + " km away) started a shared tanker order for " + req.requestedLitres() + " L. Join to split costs!",
                            "SHARED_ORDER_INVITE", "INFO", null);
                }
            }
        }

        return toDto(order, 0.0);
    }

    @Transactional(readOnly = true)
    public List<SharedOrderDto> getNearbySharedOrders(Long apartmentId) {
        Apartment apt = accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        List<SharedOrder> openOrders = sharedOrderRepository.findByStatusOrderByCreatedAtDesc(SharedOrderStatus.OPEN);
        return openOrders.stream()
                .map(o -> {
                    double dist = GeoUtils.haversineKm(
                            apt.getLatitude().doubleValue(), apt.getLongitude().doubleValue(),
                            o.getInitiatorApartment().getLatitude().doubleValue(),
                            o.getInitiatorApartment().getLongitude().doubleValue());
                    return new Object[]{o, dist};
                })
                .filter(arr -> ((double) arr[1]) <= 15.0)
                .map(arr -> toDto((SharedOrder) arr[0], (double) arr[1]))
                .toList();
    }

    @Transactional(readOnly = true)
    public SharedOrderDto getSharedOrder(Long id) {
        SharedOrder order = sharedOrderRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shared order not found"));
        return toDto(order, null);
    }

    @Transactional
    public SharedOrderDto joinSharedOrder(Long orderId, JoinSharedOrderRequest req) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(req.apartmentId());
        SharedOrder order = sharedOrderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shared order not found"));

        if (order.getStatus() != SharedOrderStatus.OPEN) {
            throw new BadRequestException("Cannot join shared order in status: " + order.getStatus());
        }
        if (order.getExpiresAt().isBefore(Instant.now())) {
            order.setStatus(SharedOrderStatus.EXPIRED);
            sharedOrderRepository.save(order);
            throw new BadRequestException("Shared order has expired");
        }
        if (participantRepository.findBySharedOrderIdAndApartmentId(orderId, apt.getId()).isPresent()) {
            throw new ConflictException("Apartment is already part of this shared order");
        }

        int newTotal = order.getTotalRequestedLitres() + req.requestedLitres();
        if (newTotal > MAX_TANKER_CAPACITY_LITRES) {
            throw new BadRequestException("Combined requirement (" + newTotal + " L) exceeds maximum 20,000 L tanker capacity");
        }

        SharedOrderParticipant participant = new SharedOrderParticipant();
        participant.setSharedOrder(order);
        participant.setApartment(apt);
        participant.setRequestedLitres(req.requestedLitres());
        participant.setCalculatedCost(BigDecimal.ZERO);
        participant.setEstimatedSavings(BigDecimal.ZERO);
        participant.setStatus("JOINED");
        order.getParticipants().add(participant);

        recalculateCosts(order);
        sharedOrderRepository.save(order);

        notificationService.createAndSend(order.getInitiatorApartment().getManager().getId(),
                order.getInitiatorApartment(),
                "Apartment Joined Shared Order " + order.getOrderCode(),
                apt.getName() + " joined with " + req.requestedLitres() + " L. Total: " + order.getTotalRequestedLitres() + " L.",
                "SHARED_ORDER_UPDATE", "INFO", null);

        return toDto(order, null);
    }

    @Transactional
    public SharedOrderDto leaveSharedOrder(Long orderId, Long apartmentId) {
        accessControlService.requireApartmentManagerOrAdmin(apartmentId);
        SharedOrder order = sharedOrderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shared order not found"));
        if (order.getStatus() != SharedOrderStatus.OPEN) {
            throw new BadRequestException("Cannot leave shared order once confirmed or assigned");
        }

        SharedOrderParticipant part = participantRepository.findBySharedOrderIdAndApartmentId(orderId, apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found in shared order"));

        order.getParticipants().remove(part);
        participantRepository.delete(part);

        if (order.getParticipants().isEmpty() || order.getInitiatorApartment().getId().equals(apartmentId)) {
            order.setStatus(SharedOrderStatus.CANCELLED);
        } else {
            recalculateCosts(order);
        }
        return toDto(sharedOrderRepository.save(order), null);
    }

    @Transactional
    public SharedOrderDto confirmSharedOrder(Long orderId, ConfirmSharedOrderRequest req) {
        accessControlService.requireApartmentManagerOrAdmin(req.apartmentId());
        SharedOrder order = sharedOrderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shared order not found"));

        if (!order.getInitiatorApartment().getId().equals(req.apartmentId())
                && !securityUtils.hasRole(RoleName.ADMIN.name())) {
            throw new ForbiddenException("Only the initiating apartment manager can confirm and assign the shared order");
        }
        if (order.getStatus() != SharedOrderStatus.OPEN) {
            throw new BadRequestException("Shared order is already " + order.getStatus());
        }

        TankerSupplier supplier = supplierRepository.findById(req.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (supplier.getApprovalStatus() != ApprovalStatus.APPROVED || !supplier.isAvailable()) {
            throw new BadRequestException("Supplier is not approved or unavailable");
        }

        Tanker tanker = tankerRepository.findByIdWithLock(req.tankerId())
                .orElseThrow(() -> new ResourceNotFoundException("Tanker not found"));
        if (!tanker.getSupplier().getId().equals(supplier.getId())) {
            throw new BadRequestException("Tanker does not belong to selected supplier");
        }
        if (tanker.getCapacityLitres() < order.getTotalRequestedLitres()) {
            throw new BadRequestException("Tanker capacity (" + tanker.getCapacityLitres()
                    + "L) is insufficient for combined shared requirement (" + order.getTotalRequestedLitres() + "L)");
        }
        if (tanker.isUnderMaintenance() || !"AVAILABLE".equalsIgnoreCase(tanker.getStatus())) {
            throw new ConflictException("Selected tanker is unavailable or under maintenance");
        }

        order.setSupplier(supplier);
        order.setTanker(tanker);
        order.setRecommendedCapacityLitres(tanker.getCapacityLitres());
        order.setEstimatedTotalCost(tanker.getPricePerTrip());
        for (SharedOrderParticipant p : order.getParticipants()) {
            p.setConfirmed(true);
            p.setStatus("CONFIRMED");
        }
        recalculateCosts(order);

        User requester = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TankerBooking booking = new TankerBooking();
        booking.setBookingCode("BK-SO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        booking.setApartment(order.getInitiatorApartment());
        booking.setSupplier(supplier);
        booking.setTanker(tanker);
        booking.setRequestedBy(requester);
        booking.setRequestedQuantityLitres(order.getTotalRequestedLitres());
        booking.setTotalPrice(tanker.getPricePerTrip());
        booking.setPriority(BookingPriority.NORMAL);
        booking.setPriorityScore(new BigDecimal("50.00"));
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        booking.setScheduledDeliveryTime(order.getScheduledDeliveryTime());
        booking.setDeliveryAddress("Shared Order Drop: " + order.getInitiatorApartment().getAddress());
        booking.setContactPhone(requester.getMobileNumber());
        booking.setNotes("Shared order " + order.getOrderCode() + " across " + order.getParticipants().size() + " apartments");
        booking = bookingRepository.save(booking);

        order.setBooking(booking);
        order.setStatus(SharedOrderStatus.ASSIGNED);
        order = sharedOrderRepository.save(order);

        for (SharedOrderParticipant p : order.getParticipants()) {
            SharedOrderDelivery d = new SharedOrderDelivery();
            d.setSharedOrder(order);
            d.setApartment(p.getApartment());
            d.setAllocatedLitres(p.getRequestedLitres());
            d.setDeliveryStatus("SCHEDULED");
            deliveryRepository.save(d);

            notificationService.createAndSend(p.getApartment().getManager().getId(), p.getApartment(),
                    "Shared Order Confirmed: " + order.getOrderCode(),
                    "Your share is " + p.getRequestedLitres() + "L for ₹" + p.getCalculatedCost() + " (Savings: ₹" + p.getEstimatedSavings() + ")",
                    "SHARED_ORDER_CONFIRMED", "INFO", null);
        }

        return toDto(order, null);
    }

    public void recalculateCosts(SharedOrder order) {
        List<SharedOrderParticipant> active = order.getParticipants();
        if (active.isEmpty()) return;

        int totalLitres = active.stream().mapToInt(SharedOrderParticipant::getRequestedLitres).sum();
        order.setTotalRequestedLitres(totalLitres);

        if (order.getTanker() == null) {
            int tier = selectCapacityTier(totalLitres);
            order.setRecommendedCapacityLitres(tier);
            order.setEstimatedTotalCost(estimateTankerCost(tier));
        }

        BigDecimal totalCost = order.getEstimatedTotalCost();
        BigDecimal soloSum = BigDecimal.ZERO;
        BigDecimal distributedSum = BigDecimal.ZERO;

        for (int i = 0; i < active.size(); i++) {
            SharedOrderParticipant p = active.get(i);
            BigDecimal solo = estimateSoloCost(p.getRequestedLitres());
            soloSum = soloSum.add(solo);

            BigDecimal share;
            if (i == active.size() - 1) {
                // Assign exact rounding remainder to last participant so total reconciles cleanly
                share = totalCost.subtract(distributedSum).max(BigDecimal.ZERO);
            } else {
                share = totalCost
                        .multiply(BigDecimal.valueOf(p.getRequestedLitres()))
                        .divide(BigDecimal.valueOf(totalLitres), 2, RoundingMode.HALF_UP);
                distributedSum = distributedSum.add(share);
            }
            p.setCalculatedCost(share);
            p.setEstimatedSavings(solo.subtract(share).max(BigDecimal.ZERO));
        }
        order.setIndividualSoloCostSum(soloSum);
    }

    public int selectCapacityTier(int totalLitres) {
        if (totalLitres <= 2000) return 2000;
        if (totalLitres <= 5000) return 5000;
        if (totalLitres <= 10000) return 10000;
        if (totalLitres <= 15000) return 15000;
        return 20000;
    }

    public BigDecimal estimateTankerCost(int capacityLitres) {
        return switch (capacityLitres) {
            case 2000 -> new BigDecimal("650.00");
            case 5000 -> new BigDecimal("1200.00");
            case 10000 -> new BigDecimal("2000.00");
            case 15000 -> new BigDecimal("2900.00");
            default -> new BigDecimal("3600.00");
        };
    }

    private BigDecimal estimateSoloCost(int requestedLitres) {
        return estimateTankerCost(selectCapacityTier(requestedLitres));
    }

    private SharedOrderDto toDto(SharedOrder o, Double distanceKm) {
        List<ParticipantDto> parts = o.getParticipants().stream()
                .map(p -> new ParticipantDto(
                        p.getId(), p.getApartment().getId(), p.getApartment().getName(),
                        p.getRequestedLitres(), p.getCalculatedCost(), p.getEstimatedSavings(),
                        p.isConfirmed(), p.getStatus(), p.getJoinedAt()))
                .toList();

        BigDecimal collectiveSavings = o.getIndividualSoloCostSum()
                .subtract(o.getEstimatedTotalCost())
                .max(BigDecimal.ZERO);

        return new SharedOrderDto(
                o.getId(), o.getOrderCode(), o.getInitiatorApartment().getId(),
                o.getInitiatorApartment().getName(),
                o.getSupplier() != null ? o.getSupplier().getId() : null,
                o.getSupplier() != null ? o.getSupplier().getBusinessName() : null,
                o.getTanker() != null ? o.getTanker().getId() : null,
                o.getRecommendedCapacityLitres(), o.getTotalRequestedLitres(),
                o.getEstimatedTotalCost(), o.getIndividualSoloCostSum(), collectiveSavings,
                o.getStatus(), o.getExpiresAt(), o.getScheduledDeliveryTime(),
                o.getBooking() != null ? o.getBooking().getId() : null,
                distanceKm, parts, o.getCreatedAt());
    }
}
