package com.aquashare.repository;

import com.aquashare.entity.WaterTank;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface WaterTankRepository extends JpaRepository<WaterTank, Long> {
    List<WaterTank> findByApartmentId(Long apartmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM WaterTank t WHERE t.id = :id")
    Optional<WaterTank> findByIdWithLock(Long id);
}
