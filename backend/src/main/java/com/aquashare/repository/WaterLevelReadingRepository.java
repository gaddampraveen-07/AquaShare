package com.aquashare.repository;

import com.aquashare.entity.WaterLevelReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface WaterLevelReadingRepository extends JpaRepository<WaterLevelReading, Long> {
    Page<WaterLevelReading> findByTankIdOrderByRecordedAtDesc(Long tankId, Pageable pageable);
    List<WaterLevelReading> findByApartmentIdAndRecordedAtBetweenOrderByRecordedAtAsc(Long apartmentId, Instant start, Instant end);
}
