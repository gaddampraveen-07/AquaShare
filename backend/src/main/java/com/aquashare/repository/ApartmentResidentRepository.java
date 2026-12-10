package com.aquashare.repository;

import com.aquashare.entity.ApartmentResident;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApartmentResidentRepository extends JpaRepository<ApartmentResident, Long> {
    @EntityGraph(attributePaths = {"user", "apartment"})
    List<ApartmentResident> findByApartmentId(Long apartmentId);

    @EntityGraph(attributePaths = {"apartment", "user"})
    Optional<ApartmentResident> findByUserId(Long userId);
}
