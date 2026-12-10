package com.aquashare.repository;

import com.aquashare.entity.Feedback;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    @EntityGraph(attributePaths = {"apartment", "submittedBy", "booking"})
    List<Feedback> findBySupplierIdOrderByCreatedAtDesc(Long supplierId);
    boolean existsByBookingId(Long bookingId);
}
