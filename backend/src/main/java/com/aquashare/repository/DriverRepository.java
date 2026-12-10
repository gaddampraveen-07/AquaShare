package com.aquashare.repository;

import com.aquashare.entity.Driver;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    @EntityGraph(attributePaths = {"user", "vehicleAssigned", "supplier"})
    List<Driver> findBySupplierId(Long supplierId);

    @EntityGraph(attributePaths = {"user", "vehicleAssigned", "supplier"})
    Optional<Driver> findByUserId(Long userId);

    boolean existsByLicenseNumber(String licenseNumber);
}
