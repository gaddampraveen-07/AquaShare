package com.aquashare.repository;

import com.aquashare.entity.SharedOrder;
import com.aquashare.enums.SharedOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SharedOrderRepository extends JpaRepository<SharedOrder, Long> {
    @EntityGraph(attributePaths = {"initiatorApartment", "participants", "participants.apartment", "supplier", "tanker"})
    List<SharedOrder> findByStatusOrderByCreatedAtDesc(SharedOrderStatus status);

    @EntityGraph(attributePaths = {"initiatorApartment", "participants", "participants.apartment", "supplier", "tanker", "booking"})
    Optional<SharedOrder> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SharedOrder s WHERE s.id = :id")
    Optional<SharedOrder> findByIdWithLock(Long id);

    List<SharedOrder> findByStatusAndExpiresAtBefore(SharedOrderStatus status, Instant cutoff);
}
