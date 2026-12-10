package com.aquashare.repository;

import com.aquashare.entity.Tanker;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TankerRepository extends JpaRepository<Tanker, Long> {
    List<Tanker> findBySupplierId(Long supplierId);
    List<Tanker> findBySupplierIdAndUnderMaintenanceFalse(Long supplierId);
    boolean existsByRegistrationNumber(String registrationNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Tanker t WHERE t.id = :id")
    Optional<Tanker> findByIdWithLock(Long id);
}
