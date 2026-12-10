package com.aquashare;

import com.aquashare.algorithm.EmergencyPriorityService;
import com.aquashare.entity.Apartment;
import com.aquashare.entity.WaterPrediction;
import com.aquashare.entity.WaterTank;
import com.aquashare.enums.BookingPriority;
import com.aquashare.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmergencyPriorityServiceTest {

    @Mock private WaterTankRepository waterTankRepository;
    @Mock private WaterPredictionRepository predictionRepository;
    @Mock private TankerBookingRepository bookingRepository;
    @Mock private SystemSettingRepository settingRepository;

    private EmergencyPriorityService service;
    private Apartment apartment;

    @BeforeEach
    void setUp() {
        service = new EmergencyPriorityService(
                waterTankRepository, predictionRepository, bookingRepository, settingRepository);

        apartment = new Apartment();
        apartment.setId(1L);
        apartment.setResidentCount(150);

        WaterTank tank = new WaterTank();
        tank.setCapacityLitres(new BigDecimal("10000"));
        tank.setCurrentLevelLitres(new BigDecimal("2000")); // 80% depleted

        WaterPrediction pred = new WaterPrediction();
        pred.setEstimatedHoursRemaining(new BigDecimal("4.00"));

        when(waterTankRepository.findByApartmentId(1L)).thenReturn(List.of(tank));
        when(predictionRepository.findTopByApartmentIdOrderByPredictedAtDesc(1L)).thenReturn(Optional.of(pred));
        when(settingRepository.findById(any())).thenReturn(Optional.empty());
    }

    @Test
    void emergencyBookingScoresHigherThanFreshNormalBookingAndStaysWithinBounds() {
        BigDecimal emergencyScore = service.calculatePriorityScore(apartment, BookingPriority.EMERGENCY, Instant.now());
        BigDecimal normalScore = service.calculatePriorityScore(apartment, BookingPriority.NORMAL, Instant.now());

        assertTrue(emergencyScore.compareTo(normalScore) > 0);
        assertTrue(emergencyScore.doubleValue() <= 100.0 && emergencyScore.doubleValue() >= 0.0);
    }

    @Test
    void agingNormalRequestReceivesAntiStarvationBoost() {
        BigDecimal freshNormal = service.calculatePriorityScore(apartment, BookingPriority.NORMAL, Instant.now());
        BigDecimal agedNormal = service.calculatePriorityScore(
                apartment, BookingPriority.NORMAL, Instant.now().minus(3, ChronoUnit.HOURS));

        assertTrue(agedNormal.compareTo(freshNormal) > 0,
                "Aged normal request should score higher to prevent permanent starvation");
    }
}
