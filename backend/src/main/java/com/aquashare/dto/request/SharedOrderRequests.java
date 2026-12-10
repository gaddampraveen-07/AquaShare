package com.aquashare.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public final class SharedOrderRequests {
    private SharedOrderRequests() {}

    public record CreateSharedOrderRequest(
            @NotNull Long apartmentId,
            @Min(1000) int requestedLitres,
            @NotNull Instant scheduledDeliveryTime,
            Instant expiresAt
    ) {}

    public record JoinSharedOrderRequest(
            @NotNull Long apartmentId,
            @Min(1000) int requestedLitres
    ) {}

    public record ConfirmSharedOrderRequest(
            @NotNull Long apartmentId,
            @NotNull Long supplierId,
            @NotNull Long tankerId
    ) {}
}
