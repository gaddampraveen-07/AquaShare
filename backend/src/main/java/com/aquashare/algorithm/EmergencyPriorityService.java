package com.aquashare.algorithm;

import com.aquashare.entity.Apartment;
import com.aquashare.entity.TankerBooking;
import com.aquashare.entity.WaterPrediction;
import com.aquashare.entity.WaterTank;
import com.aquashare.enums.BookingPriority;
import com.aquashare.enums.BookingStatus;
import com.aquashare.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

@Service
public class EmergencyPriorityService {

    private final WaterTankRepository waterTankRepository;
    private final WaterPredictionRepository predictionRepository;
    private final TankerBookingRepository bookingRepository;
    private final SystemSettingRepository settingRepository;

    public EmergencyPriorityService(WaterTankRepository waterTankRepository,
                                    WaterPredictionRepository predictionRepository,
                                    TankerBookingRepository bookingRepository,
                                    SystemSettingRepository settingRepository) {
        this.waterTankRepository = waterTankRepository;
        this.predictionRepository = predictionRepository;
        this.bookingRepository = bookingRepository;
        this.settingRepository = settingRepository;
    }

    @Transactional(readOnly = true)
    public BigDecimal calculatePriorityScore(Apartment apartment, BookingPriority priority, Instant createdAt) {
        List<WaterTank> tanks = waterTankRepository.findByApartmentId(apartment.getId());
        BigDecimal totalCap = tanks.stream().map(WaterTank::getCapacityLitres).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = tanks.stream().map(WaterTank::getCurrentLevelLitres).reduce(BigDecimal.ZERO, BigDecimal::add);

        double remainingPct = totalCap.compareTo(BigDecimal.ZERO) > 0
                ? remaining.multiply(BigDecimal.valueOf(100)).divide(totalCap, 2, RoundingMode.HALF_UP).doubleValue()
                : 50.0;
        double shortageSeverityScore = Math.max(0.0, Math.min(100.0, 100.0 - remainingPct));

        double hoursRemaining = predictionRepository.findTopByApartmentIdOrderByPredictedAtDesc(apartment.getId())
                .map(WaterPrediction::getEstimatedHoursRemaining)
                .map(BigDecimal::doubleValue)
                .orElse(24.0);
        // <= 0h -> 100, >= 24h -> 0
        double remainingTimeScore = Math.max(0.0, Math.min(100.0, ((24.0 - Math.min(24.0, hoursRemaining)) / 24.0) * 100.0));

        // Affected residents normalized against 300 resident benchmark
        double residentScore = Math.max(0.0, Math.min(100.0, (apartment.getResidentCount() / 300.0) * 100.0));

        long waitingMinutes = createdAt != null ? Math.max(0, Duration.between(createdAt, Instant.now()).toMinutes()) : 0;
        // Anti-starvation: waiting time reaches 100 over 180 minutes (and normal requests also gain age boost)
        double waitingScore = Math.max(0.0, Math.min(100.0, (waitingMinutes / 180.0) * 100.0));

        double wSeverity = getWeight("priority.weight.shortage_severity", 0.40);
        double wTime = getWeight("priority.weight.remaining_time", 0.30);
        double wRes = getWeight("priority.weight.affected_residents", 0.20);
        double wWait = getWeight("priority.weight.waiting_time", 0.10);

        double baseScore = shortageSeverityScore * wSeverity
                + remainingTimeScore * wTime
                + residentScore * wRes
                + waitingScore * wWait;

        // Emergency requests get a bounded +15 boost, while anti-starvation adds up to +20 after 2h wait
        if (priority == BookingPriority.EMERGENCY) {
            baseScore += 15.0;
        } else if (waitingMinutes > 120) {
            baseScore += Math.min(20.0, (waitingMinutes - 120) * 0.25);
        }

        double clamped = Math.max(0.0, Math.min(100.0, baseScore));
        return BigDecimal.valueOf(clamped).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public int recalculateAllPendingPriorities() {
        List<TankerBooking> pending = bookingRepository.findByStatusIn(
                List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED));
        if (pending.isEmpty()) {
            return 0;
        }
        PriorityQueue<TankerBooking> queue = new PriorityQueue<>(
                Comparator.comparing(TankerBooking::getPriorityScore).reversed()
                        .thenComparing(TankerBooking::getCreatedAt));

        for (TankerBooking booking : pending) {
            BigDecimal score = calculatePriorityScore(booking.getApartment(), booking.getPriority(), booking.getCreatedAt());
            booking.setPriorityScore(score);
            queue.offer(booking);
        }
        while (!queue.isEmpty()) {
            bookingRepository.save(queue.poll());
        }
        return pending.size();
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
