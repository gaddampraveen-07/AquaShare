package com.aquashare.repository;

import com.aquashare.entity.DeliveryVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.Optional;

public interface DeliveryVerificationRepository extends JpaRepository<DeliveryVerification, Long> {
    Optional<DeliveryVerification> findByBookingId(Long bookingId);

    @Modifying
    @Query("DELETE FROM DeliveryVerification d WHERE d.verified = false AND d.otpExpiresAt < :cutoff")
    int deleteExpiredUnverified(Instant cutoff);
}
