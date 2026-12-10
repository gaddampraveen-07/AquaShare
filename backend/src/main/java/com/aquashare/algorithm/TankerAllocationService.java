package com.aquashare.algorithm;

import com.aquashare.dto.response.BookingResponses.TankerRecommendationDto;
import com.aquashare.entity.Apartment;
import com.aquashare.entity.Tanker;
import com.aquashare.entity.TankerSupplier;
import com.aquashare.enums.ApprovalStatus;
import com.aquashare.enums.BookingStatus;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import com.aquashare.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class TankerAllocationService {

    public static final List<BookingStatus> ACTIVE_SLOT_STATUSES = List.of(
            BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.DRIVER_ASSIGNED,
            BookingStatus.DISPATCHED, BookingStatus.IN_TRANSIT, BookingStatus.ARRIVED
    );

    private final ApartmentRepository apartmentRepository;
    private final TankerSupplierRepository supplierRepository;
    private final TankerRepository tankerRepository;
    private final TankerBookingRepository bookingRepository;
    private final SystemSettingRepository settingRepository;

    public TankerAllocationService(ApartmentRepository apartmentRepository,
                                   TankerSupplierRepository supplierRepository,
                                   TankerRepository tankerRepository,
                                   TankerBookingRepository bookingRepository,
                                   SystemSettingRepository settingRepository) {
        this.apartmentRepository = apartmentRepository;
        this.supplierRepository = supplierRepository;
        this.tankerRepository = tankerRepository;
        this.bookingRepository = bookingRepository;
        this.settingRepository = settingRepository;
    }

    @Transactional(readOnly = true)
    public List<TankerRecommendationDto> recommendTankers(Long apartmentId, int requiredLitres,
                                                          Instant requestedTime, boolean emergency) {
        Apartment apt = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));

        Instant targetTime = requestedTime != null ? requestedTime : Instant.now().plus(2, ChronoUnit.HOURS);
        Instant windowStart = targetTime.minus(2, ChronoUnit.HOURS);
        Instant windowEnd = targetTime.plus(2, ChronoUnit.HOURS);

        List<TankerSupplier> approvedSuppliers = supplierRepository
                .findByApprovalStatusAndAvailableTrue(ApprovalStatus.APPROVED);

        record Candidate(TankerSupplier supplier, Tanker tanker, double distanceKm,
                         int etaMinutes, BigDecimal price, double capacityFit) {}

        List<Candidate> candidates = new ArrayList<>();
        for (TankerSupplier sup : approvedSuppliers) {
            double distKm = GeoUtils.haversineKm(
                    apt.getLatitude().doubleValue(), apt.getLongitude().doubleValue(),
                    sup.getLatitude().doubleValue(), sup.getLongitude().doubleValue());
            int etaMinutes = Math.max(30, sup.getAvgDeliveryMinutes() + (int) Math.round(distKm * 3.0));

            List<Tanker> tankers = tankerRepository.findBySupplierIdAndUnderMaintenanceFalse(sup.getId());
            for (Tanker tanker : tankers) {
                if (!"AVAILABLE".equalsIgnoreCase(tanker.getStatus())) {
                    continue;
                }
                if (tanker.getCapacityLitres() < requiredLitres) {
                    continue;
                }
                boolean conflict = bookingRepository.existsConflictingBooking(
                        tanker.getId(), ACTIVE_SLOT_STATUSES, windowStart, windowEnd);
                if (conflict) {
                    continue;
                }
                BigDecimal tripPrice = tanker.getPricePerTrip();
                if (emergency) {
                    BigDecimal mult = BigDecimal.ONE.add(
                            sup.getEmergencySurchargePct().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
                    tripPrice = tripPrice.multiply(mult).setScale(2, RoundingMode.HALF_UP);
                }
                double capacityFit = (double) requiredLitres / tanker.getCapacityLitres();
                candidates.add(new Candidate(sup, tanker, distKm, etaMinutes, tripPrice, capacityFit));
            }
        }

        if (candidates.isEmpty()) {
            return List.of();
        }

        double maxDist = candidates.stream().mapToDouble(Candidate::distanceKm).max().orElse(1.0);
        double maxEta = candidates.stream().mapToDouble(Candidate::etaMinutes).max().orElse(1.0);
        double maxPrice = candidates.stream().mapToDouble(c -> c.price().doubleValue()).max().orElse(1.0);
        double minDist = candidates.stream().mapToDouble(Candidate::distanceKm).min().orElse(0.0);
        double minEta = candidates.stream().mapToDouble(Candidate::etaMinutes).min().orElse(0.0);
        double minPrice = candidates.stream().mapToDouble(c -> c.price().doubleValue()).min().orElse(0.0);

        double wTime = getWeight("allocation.weight.delivery_time", 0.30);
        double wDist = getWeight("allocation.weight.distance", 0.25);
        double wPrice = getWeight("allocation.weight.price", 0.20);
        double wRating = getWeight("allocation.weight.rating", 0.15);
        double wCap = getWeight("allocation.weight.capacity", 0.10);

        List<TankerRecommendationDto> ranked = new ArrayList<>();
        for (Candidate c : candidates) {
            double normTime = normalizeInverse(c.etaMinutes(), minEta, maxEta);
            double normDist = normalizeInverse(c.distanceKm(), minDist, maxDist);
            double normPrice = normalizeInverse(c.price().doubleValue(), minPrice, maxPrice);
            double normRating = Math.min(1.0, c.supplier().getRating().doubleValue() / 5.0);
            double normCap = c.capacityFit();

            double score = (normTime * wTime + normDist * wDist + normPrice * wPrice
                    + normRating * wRating + normCap * wCap) * 100.0;
            score = Math.round(score * 100.0) / 100.0;

            String reason = String.format("%.1f km away, ~%d min ETA, %.1f★ rating, %dL fit",
                    c.distanceKm(), c.etaMinutes(), c.supplier().getRating(), c.tanker().getCapacityLitres());

            ranked.add(new TankerRecommendationDto(
                    c.supplier().getId(),
                    c.supplier().getBusinessName(),
                    c.tanker().getId(),
                    c.tanker().getRegistrationNumber(),
                    c.tanker().getCapacityLitres(),
                    c.price(),
                    c.distanceKm(),
                    c.etaMinutes(),
                    c.supplier().getRating(),
                    score,
                    reason
            ));
        }

        ranked.sort(Comparator.comparingDouble(TankerRecommendationDto::allocationScore).reversed());
        return ranked;
    }

    private double normalizeInverse(double val, double min, double max) {
        if (Math.abs(max - min) < 1e-6) {
            return 1.0;
        }
        return Math.max(0.0, 1.0 - ((val - min) / (max - min)));
    }

    private double getWeight(String key, double fallback) {
        return settingRepository.findById(key)
                .map(s -> {
                    try {
                        return Double.parseDouble(s.getSettingValue());
                    } catch (NumberFormatException e) {
                        return fallback;
                    }
                })
                .orElse(fallback);
    }
}
