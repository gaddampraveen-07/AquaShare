package com.aquashare.service;

import com.aquashare.dto.response.ApartmentResponses.PredictionDto;
import com.aquashare.entity.*;
import com.aquashare.enums.RiskLevel;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class WaterPredictionService {

    private static final String ESTIMATE_DISCLAIMER =
            "Estimated using historical weighted moving average; actual depletion may vary with usage.";

    private final ApartmentRepository apartmentRepository;
    private final WaterTankRepository waterTankRepository;
    private final WaterConsumptionRecordRepository consumptionRepository;
    private final WaterPredictionRepository predictionRepository;
    private final SystemSettingRepository settingRepository;
    private final NotificationService notificationService;
    private final ApartmentResidentRepository residentRepository;

    public WaterPredictionService(ApartmentRepository apartmentRepository,
                                  WaterTankRepository waterTankRepository,
                                  WaterConsumptionRecordRepository consumptionRepository,
                                  WaterPredictionRepository predictionRepository,
                                  SystemSettingRepository settingRepository,
                                  NotificationService notificationService,
                                  ApartmentResidentRepository residentRepository) {
        this.apartmentRepository = apartmentRepository;
        this.waterTankRepository = waterTankRepository;
        this.consumptionRepository = consumptionRepository;
        this.predictionRepository = predictionRepository;
        this.settingRepository = settingRepository;
        this.notificationService = notificationService;
        this.residentRepository = residentRepository;
    }

    @Transactional
    public PredictionDto calculateAndSavePrediction(Long apartmentId, boolean sendAlerts) {
        Apartment apt = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));

        List<WaterTank> tanks = waterTankRepository.findByApartmentId(apartmentId);
        BigDecimal remainingWater = tanks.stream()
                .map(WaterTank::getCurrentLevelLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCapacity = tanks.stream()
                .map(WaterTank::getCapacityLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<WaterConsumptionRecord> recentRecords =
                consumptionRepository.findTop20ByApartmentIdOrderByPeriodEndDesc(apartmentId);

        BigDecimal avgHourlyConsumption;
        String confidence;

        if (recentRecords.isEmpty()) {
            double defaultPerResident = getSettingDouble("prediction.default_consumption_per_resident_lph", 6.0);
            avgHourlyConsumption = BigDecimal.valueOf(defaultPerResident * Math.max(1, apt.getResidentCount()))
                    .setScale(2, RoundingMode.HALF_UP);
            confidence = "LOW_DEFAULT_ESTIMATE";
        } else {
            // Weighted moving average: recentRecords is ordered DESC (index 0 = most recent)
            int n = recentRecords.size();
            BigDecimal weightedSum = BigDecimal.ZERO;
            long totalWeight = 0;
            for (int i = 0; i < n; i++) {
                long weight = n - i;
                weightedSum = weightedSum.add(recentRecords.get(i).getHourlyRateLitres()
                        .multiply(BigDecimal.valueOf(weight)));
                totalWeight += weight;
            }
            avgHourlyConsumption = totalWeight > 0
                    ? weightedSum.divide(BigDecimal.valueOf(totalWeight), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            confidence = n >= 5 ? "HIGH" : (n >= 2 ? "MEDIUM" : "LOW");
        }

        double normalHours = getSettingDouble("prediction.normal_hours_threshold", 24.0);
        double lowHours = getSettingDouble("prediction.low_hours_threshold", 12.0);
        double highHours = getSettingDouble("prediction.high_hours_threshold", 4.0);
        double safetyBufferHours = getSettingDouble("prediction.safety_buffer_hours", 1.0);
        double typicalDeliveryLeadHours = 3.0;

        BigDecimal estimatedHoursRemaining;
        Instant depletionTime = null;
        Instant recommendedBookingTime = null;
        Instant now = Instant.now();

        if (avgHourlyConsumption.compareTo(BigDecimal.ZERO) <= 0) {
            estimatedHoursRemaining = new BigDecimal("999.00");
        } else {
            estimatedHoursRemaining = remainingWater
                    .divide(avgHourlyConsumption, 2, RoundingMode.HALF_UP);
            long minutesRemaining = estimatedHoursRemaining.multiply(BigDecimal.valueOf(60)).longValue();
            depletionTime = now.plus(minutesRemaining, ChronoUnit.MINUTES);
            long leadMinutes = Math.round((typicalDeliveryLeadHours + safetyBufferHours) * 60);
            Instant idealBookAt = depletionTime.minus(leadMinutes, ChronoUnit.MINUTES);
            recommendedBookingTime = idealBookAt.isBefore(now) ? now : idealBookAt;
        }

        RiskLevel riskLevel = classifyRisk(estimatedHoursRemaining.doubleValue(), normalHours, lowHours, highHours);
        int recommendedQty = recommendTankerQuantity(totalCapacity.subtract(remainingWater).max(BigDecimal.ZERO));
        boolean immediateBooking = estimatedHoursRemaining.doubleValue() <= (typicalDeliveryLeadHours + safetyBufferHours);

        RiskLevel previousRisk = predictionRepository.findTopByApartmentIdOrderByPredictedAtDesc(apartmentId)
                .map(WaterPrediction::getRiskLevel)
                .orElse(null);

        WaterPrediction prediction = new WaterPrediction();
        prediction.setApartment(apt);
        prediction.setRemainingWaterLitres(remainingWater);
        prediction.setTotalCapacityLitres(totalCapacity);
        prediction.setAvgHourlyConsumption(avgHourlyConsumption);
        prediction.setEstimatedHoursRemaining(estimatedHoursRemaining);
        prediction.setEstimatedDepletionTime(depletionTime);
        prediction.setRiskLevel(riskLevel);
        prediction.setRecommendedTankerLitres(recommendedQty);
        prediction.setRecommendedBookingTime(recommendedBookingTime);
        prediction.setConfidenceIndicator(confidence);
        prediction.setEstimateDisclaimer(ESTIMATE_DISCLAIMER);
        prediction.setPredictedAt(now);
        prediction = predictionRepository.save(prediction);

        if (sendAlerts && (riskLevel == RiskLevel.CRITICAL || riskLevel == RiskLevel.HIGH || riskLevel == RiskLevel.LOW)
                && riskLevel != previousRisk) {
            dispatchShortageAlerts(apt, prediction);
        }

        return toDto(prediction, immediateBooking);
    }

    public RiskLevel classifyRisk(double hoursRemaining, double normalThreshold,
                                  double lowThreshold, double highThreshold) {
        if (hoursRemaining <= highThreshold) {
            return RiskLevel.CRITICAL;
        }
        if (hoursRemaining <= lowThreshold) {
            return RiskLevel.HIGH;
        }
        if (hoursRemaining <= normalThreshold) {
            return RiskLevel.LOW;
        }
        return RiskLevel.NORMAL;
    }

    public int recommendTankerQuantity(BigDecimal deficitLitres) {
        double d = deficitLitres.doubleValue();
        if (d <= 2500) return 2000;
        if (d <= 6000) return 5000;
        if (d <= 11500) return 10000;
        if (d <= 16500) return 15000;
        return 20000;
    }

    private void dispatchShortageAlerts(Apartment apt, WaterPrediction p) {
        String severity = p.getRiskLevel() == RiskLevel.CRITICAL ? "CRITICAL" : "WARNING";
        String title = p.getRiskLevel() == RiskLevel.CRITICAL
                ? "Critical Water Shortage Alert"
                : "Water Shortage Warning (" + p.getRiskLevel() + ")";
        String msg = String.format("%s has %.0f L remaining (~%.1f hrs at %.0f L/hr). Recommended tanker: %d L.",
                apt.getName(), p.getRemainingWaterLitres(), p.getEstimatedHoursRemaining(),
                p.getAvgHourlyConsumption(), p.getRecommendedTankerLitres());

        String eventKey = "SHORTAGE_" + p.getRiskLevel() + "_APT_" + apt.getId();
        notificationService.createAndSend(apt.getManager().getId(), apt, title, msg,
                "SHORTAGE_" + p.getRiskLevel(), severity, eventKey);

        residentRepository.findByApartmentId(apt.getId()).forEach(res ->
                notificationService.createAndSend(res.getUser().getId(), apt, title,
                        "Community reserve is " + p.getRiskLevel() + " (~" + p.getEstimatedHoursRemaining() + " hrs left). Please conserve water.",
                        "SHORTAGE_" + p.getRiskLevel(), severity, "RES_" + eventKey)
        );
    }

    @Transactional(readOnly = true)
    public List<PredictionDto> getPredictionHistory(Long apartmentId) {
        double safetyBufferHours = getSettingDouble("prediction.safety_buffer_hours", 1.0);
        return predictionRepository.findTop20ByApartmentIdOrderByPredictedAtDesc(apartmentId).stream()
                .map(p -> toDto(p, p.getEstimatedHoursRemaining().doubleValue() <= (3.0 + safetyBufferHours)))
                .toList();
    }

    private double getSettingDouble(String key, double fallback) {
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

    private PredictionDto toDto(WaterPrediction p, boolean immediateBooking) {
        return new PredictionDto(
                p.getId(),
                p.getApartment().getId(),
                p.getApartment().getName(),
                p.getRemainingWaterLitres(),
                p.getTotalCapacityLitres(),
                p.getAvgHourlyConsumption(),
                p.getEstimatedHoursRemaining(),
                p.getEstimatedDepletionTime(),
                p.getRiskLevel(),
                p.getRecommendedTankerLitres(),
                p.getRecommendedBookingTime(),
                immediateBooking,
                p.getConfidenceIndicator(),
                p.getEstimateDisclaimer(),
                p.getPredictedAt()
        );
    }
}
