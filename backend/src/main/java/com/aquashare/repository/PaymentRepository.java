package com.aquashare.repository;

import com.aquashare.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBookingId(Long bookingId);
    List<Payment> findByApartmentIdOrderByCreatedAtDesc(Long apartmentId);
}
