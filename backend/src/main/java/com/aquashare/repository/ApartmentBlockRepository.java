package com.aquashare.repository;

import com.aquashare.entity.ApartmentBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApartmentBlockRepository extends JpaRepository<ApartmentBlock, Long> {
    List<ApartmentBlock> findByApartmentId(Long apartmentId);
}
