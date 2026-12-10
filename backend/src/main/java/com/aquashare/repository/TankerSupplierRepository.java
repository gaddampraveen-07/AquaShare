package com.aquashare.repository;

import com.aquashare.entity.TankerSupplier;
import com.aquashare.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TankerSupplierRepository extends JpaRepository<TankerSupplier, Long> {
    @EntityGraph(attributePaths = {"user"})
    Optional<TankerSupplier> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user"})
    List<TankerSupplier> findByApprovalStatusAndAvailableTrue(ApprovalStatus status);

    @EntityGraph(attributePaths = {"user"})
    List<TankerSupplier> findByApprovalStatus(ApprovalStatus status);

    boolean existsByLicenseNumber(String licenseNumber);
}
