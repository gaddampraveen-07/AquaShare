package com.aquashare.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class ApartmentRequests {
    private ApartmentRequests() {}

    public record BlockInput(
            @NotBlank String blockName,
            @Min(1) int totalFloors,
            @Min(1) int totalFlats
    ) {}

    public record CreateApartmentRequest(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Size(max = 300) String address,
            @NotBlank @Size(max = 80) String city,
            @NotBlank @Size(max = 15) String pincode,
            @NotNull BigDecimal latitude,
            @NotNull BigDecimal longitude,
            @Min(1) int totalBlocks,
            @Min(1) int totalFlats,
            @Min(1) int residentCount,
            BigDecimal monthlyWaterChargePerFlat,
            List<BlockInput> blocks
    ) {}

    public record CreateInvitationRequest(
            @Min(1) @Max(500) Integer maxUses,
            @Min(1) @Max(365) Integer validDays
    ) {}

    public record CreateTankRequest(
            @NotBlank @Size(max = 100) String tankName,
            @NotBlank String tankType,
            @NotNull @DecimalMin("500.00") BigDecimal capacityLitres,
            @NotNull @DecimalMin("0.00") BigDecimal currentLevelLitres,
            @NotNull @DecimalMin("0.00") BigDecimal minThresholdLitres
    ) {}

    public record TankMaintenanceRequest(
            boolean underMaintenance,
            String maintenanceNotes
    ) {}

    public record RecordReadingRequest(
            @NotNull @DecimalMin("0.00") BigDecimal levelLitres,
            @DecimalMin("0.00") BigDecimal consumptionLitres,
            @DecimalMin("0.00") BigDecimal municipalSupplyLitres,
            @DecimalMin("0.00") BigDecimal tankerSupplyLitres,
            String sourceType,
            String notes,
            Instant recordedAt
    ) {}
}
