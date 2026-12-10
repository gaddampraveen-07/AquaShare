package com.aquashare.repository;

import com.aquashare.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    Page<Expense> findByApartmentIdOrderByExpenseDateDesc(Long apartmentId, Pageable pageable);
    List<Expense> findByApartmentIdAndExpenseDateBetweenOrderByExpenseDateAsc(Long apartmentId, Instant start, Instant end);
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateAsc(Instant start, Instant end);
    boolean existsByBookingId(Long bookingId);
}
