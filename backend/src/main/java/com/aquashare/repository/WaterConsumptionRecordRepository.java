package com.aquashare.repository;

import com.aquashare.entity.WaterConsumptionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface WaterConsumptionRecordRepository extends JpaRepository<WaterConsumptionRecord, Long> {
    List<WaterConsumptionRecord> findTop20ByApartmentIdOrderByPeriodEndDesc(Long apartmentId);
    List<WaterConsumptionRecord> findByApartmentIdAndPeriodEndBetweenOrderByPeriodEndAsc(Long apartmentId, Instant start, Instant end);
    List<WaterConsumptionRecord> findByPeriodEndBetweenOrderByPeriodEndAsc(Instant start, Instant end);
}
