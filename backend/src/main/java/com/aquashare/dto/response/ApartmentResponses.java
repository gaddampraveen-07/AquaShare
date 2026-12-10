package com.aquashare.dto.response;

import com.aquashare.enums.RiskLevel;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ApartmentResponses {
    private ApartmentResponses() {}

    public record BlockDto(Long id, String blockName, int totalFloors, int totalFlats) {}

    public record ApartmentDto(
            Long id,
            String name,
            String address,
            String city,
            String pincode,
            BigDecimal latitude,
            BigDecimal longitude,
            int totalBlocks,
            int totalFlats,
            int residentCount,
            BigDecimal monthlyWaterChargePerFlat,
            Long managerId,
            String managerName,
            List<BlockDto> blocks,
            Instant createdAt
    ) {}

    public record ResidentDto(
            Long id,
            Long userId,
            String fullName,
            String email,
            String mobileNumber,
            String blockName,
            String flatNumber,
            int familyMembers,
            boolean verified,
            Instant joinedAt
    ) {}

    public record InvitationDto(
            Long id,
            String code,
            int maxUses,
            int usedCount,
            boolean active,
            Instant expiresAt,
            Instant createdAt
    ) {}

    public record WaterTankDto(
            Long id,
            Long apartmentId,
            String tankName,
            String tankType,
            BigDecimal capacityLitres,
            BigDecimal currentLevelLitres,
            BigDecimal minThresholdLitres,
            double percentageFull,
            boolean underMaintenance,
            String maintenanceNotes,
            Instant lastReadingAt
    ) {}

    public record WaterReadingDto(
            Long id,
            Long tankId,
            String tankName,
            BigDecimal levelLitres,
            BigDecimal consumptionLitres,
            BigDecimal municipalSupplyLitres,
            BigDecimal tankerSupplyLitres,
            String sourceType,
            String notes,
            Instant recordedAt
    ) {}

    public record ConsumptionRecordDto(
            Long id,
            Long apartmentId,
            Long tankId,
            Instant periodStart,
            Instant periodEnd,
            BigDecimal consumedLitres,
            BigDecimal hourlyRateLitres,
            BigDecimal municipalInputLitres,
            BigDecimal tankerInputLitres
    ) {}

    public record PredictionDto(
            Long id,
            Long apartmentId,
            String apartmentName,
            BigDecimal remainingWaterLitres,
            BigDecimal totalCapacityLitres,
            BigDecimal avgHourlyConsumption,
            BigDecimal estimatedHoursRemaining,
            Instant estimatedDepletionTime,
            RiskLevel riskLevel,
            int recommendedTankerLitres,
            Instant recommendedBookingTime,
            boolean immediateBookingRecommended,
            String confidenceIndicator,
            String estimateDisclaimer,
            Instant predictedAt
    ) {}

    public record ManagerDashboardDto(
            ApartmentDto apartment,
            BigDecimal currentWaterLitres,
            BigDecimal totalTankCapacityLitres,
            double fillPercentage,
            BigDecimal waterConsumedTodayLitres,
            BigDecimal avgHourlyConsumptionLitres,
            BigDecimal estimatedHoursRemaining,
            RiskLevel riskLevel,
            long activeBookingsCount,
            BigDecimal monthlyExpenditure,
            long registeredResidentsCount,
            PredictionDto latestPrediction,
            List<WaterTankDto> tanks
    ) {}
}
