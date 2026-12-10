package com.aquashare.repository;

import com.aquashare.entity.WaterPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WaterPredictionRepository extends JpaRepository<WaterPrediction, Long> {
    Optional<WaterPrediction> findTopByApartmentIdOrderByPredictedAtDesc(Long apartmentId);
    List<WaterPrediction> findTop20ByApartmentIdOrderByPredictedAtDesc(Long apartmentId);
}
