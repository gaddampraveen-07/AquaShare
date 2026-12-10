package com.aquashare.entity;

import com.aquashare.enums.RiskLevel;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "water_predictions")
public class WaterPrediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "remaining_water_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal remainingWaterLitres;

    @Column(name = "total_capacity_litres", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCapacityLitres;

    @Column(name = "avg_hourly_consumption", nullable = false, precision = 12, scale = 2)
    private BigDecimal avgHourlyConsumption;

    @Column(name = "estimated_hours_remaining", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedHoursRemaining;

    @Column(name = "estimated_depletion_time")
    private Instant estimatedDepletionTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Column(name = "recommended_tanker_litres", nullable = false)
    private int recommendedTankerLitres;

    @Column(name = "recommended_booking_time")
    private Instant recommendedBookingTime;

    @Column(name = "confidence_indicator", nullable = false, length = 30)
    private String confidenceIndicator;

    @Column(name = "estimate_disclaimer", nullable = false, length = 255)
    private String estimateDisclaimer;

    @Column(name = "predicted_at", nullable = false)
    private Instant predictedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public BigDecimal getRemainingWaterLitres() { return remainingWaterLitres; }
    public void setRemainingWaterLitres(BigDecimal remainingWaterLitres) { this.remainingWaterLitres = remainingWaterLitres; }
    public BigDecimal getTotalCapacityLitres() { return totalCapacityLitres; }
    public void setTotalCapacityLitres(BigDecimal totalCapacityLitres) { this.totalCapacityLitres = totalCapacityLitres; }
    public BigDecimal getAvgHourlyConsumption() { return avgHourlyConsumption; }
    public void setAvgHourlyConsumption(BigDecimal avgHourlyConsumption) { this.avgHourlyConsumption = avgHourlyConsumption; }
    public BigDecimal getEstimatedHoursRemaining() { return estimatedHoursRemaining; }
    public void setEstimatedHoursRemaining(BigDecimal estimatedHoursRemaining) { this.estimatedHoursRemaining = estimatedHoursRemaining; }
    public Instant getEstimatedDepletionTime() { return estimatedDepletionTime; }
    public void setEstimatedDepletionTime(Instant estimatedDepletionTime) { this.estimatedDepletionTime = estimatedDepletionTime; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public int getRecommendedTankerLitres() { return recommendedTankerLitres; }
    public void setRecommendedTankerLitres(int recommendedTankerLitres) { this.recommendedTankerLitres = recommendedTankerLitres; }
    public Instant getRecommendedBookingTime() { return recommendedBookingTime; }
    public void setRecommendedBookingTime(Instant recommendedBookingTime) { this.recommendedBookingTime = recommendedBookingTime; }
    public String getConfidenceIndicator() { return confidenceIndicator; }
    public void setConfidenceIndicator(String confidenceIndicator) { this.confidenceIndicator = confidenceIndicator; }
    public String getEstimateDisclaimer() { return estimateDisclaimer; }
    public void setEstimateDisclaimer(String estimateDisclaimer) { this.estimateDisclaimer = estimateDisclaimer; }
    public Instant getPredictedAt() { return predictedAt; }
    public void setPredictedAt(Instant predictedAt) { this.predictedAt = predictedAt; }
}
