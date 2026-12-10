package com.aquashare.dto.response;

import com.aquashare.enums.SharedOrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class SharedOrderResponses {
    private SharedOrderResponses() {}

    public record ParticipantDto(
            Long id,
            Long apartmentId,
            String apartmentName,
            int requestedLitres,
            BigDecimal calculatedCost,
            BigDecimal estimatedSavings,
            boolean confirmed,
            String status,
            Instant joinedAt
    ) {}

    public record SharedOrderDto(
            Long id,
            String orderCode,
            Long initiatorApartmentId,
            String initiatorApartmentName,
            Long supplierId,
            String supplierName,
            Long tankerId,
            int recommendedCapacityLitres,
            int totalRequestedLitres,
            BigDecimal estimatedTotalCost,
            BigDecimal individualSoloCostSum,
            BigDecimal collectiveSavings,
            SharedOrderStatus status,
            Instant expiresAt,
            Instant scheduledDeliveryTime,
            Long bookingId,
            Double distanceKm,
            List<ParticipantDto> participants,
            Instant createdAt
    ) {}
}
