package com.aquashare.dto.response;

import java.time.Instant;
import java.util.Set;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserProfileResponse user
) {
    public record UserProfileResponse(
            Long id,
            String fullName,
            String email,
            String mobileNumber,
            boolean active,
            Set<String> roles,
            Long apartmentId,
            String apartmentName,
            Long supplierId,
            String supplierApprovalStatus,
            Long driverId,
            Instant createdAt
    ) {}
}
