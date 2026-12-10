package com.aquashare;

import com.aquashare.dto.response.ApartmentResponses.PredictionDto;
import com.aquashare.entity.*;
import com.aquashare.enums.RiskLevel;
import com.aquashare.repository.*;
import com.aquashare.service.NotificationService;
import com.aquashare.service.WaterPredictionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WaterPredictionServiceTest {

    @Mock private ApartmentRepository apartmentRepository;
    @Mock private WaterTankRepository waterTankRepository;
    @Mock private WaterConsumptionRecordRepository consumptionRepository;
    @Mock private WaterPredictionRepository predictionRepository;
    @Mock private SystemSettingRepository settingRepository;
    @Mock private NotificationService notificationService;
    @Mock private ApartmentResidentRepository residentRepository;

    private WaterPredictionService service;
    private Apartment apartment;
    private WaterTank tank;

    @BeforeEach
    void setUp() {
        service = new WaterPredictionService(
                apartmentRepository, waterTankRepository, consumptionRepository,
                predictionRepository, settingRepository, notificationService, residentRepository);

        User manager = new User();
        manager.setId(2L);
        apartment = new Apartment();
        apartment.setId(1L);
        apartment.setName("Jubilee Crest Residency");
        apartment.setResidentCount(100);
        apartment.setManager(manager);

        tank = new WaterTank();
        tank.setId(1L);
        tank.setApartment(apartment);
        tank.setCapacityLitres(new BigDecimal("10000.00"));
        tank.setCurrentLevelLitres(new BigDecimal("2000.00"));

        when(apartmentRepository.findById(1L)).thenReturn(Optional.of(apartment));
        when(waterTankRepository.findByApartmentId(1L)).thenReturn(List.of(tank));
        when(settingRepository.findById(any())).thenReturn(Optional.empty());
        when(predictionRepository.findTopByApartmentIdOrderByPredictedAtDesc(1L)).thenReturn(Optional.empty());
        when(predictionRepository.save(any())).thenAnswer(inv -> {
            WaterPrediction p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });
    }

    @Test
    void criticalShortageAt4HoursTriggersImmediateBookingRecommendation() {
        WaterConsumptionRecord rec = new WaterConsumptionRecord();
        rec.setHourlyRateLitres(new BigDecimal("500.00"));
        rec.setPeriodEnd(Instant.now());
        when(consumptionRepository.findTop20ByApartmentIdOrderByPeriodEndDesc(1L)).thenReturn(List.of(rec));

        PredictionDto dto = service.calculateAndSavePrediction(1L, true);

        assertEquals(0, new BigDecimal("4.00").compareTo(dto.estimatedHoursRemaining()));
        assertEquals(RiskLevel.CRITICAL, dto.riskLevel());
        assertTrue(dto.immediateBookingRecommended());
        assertEquals(10000, dto.recommendedTankerLitres()); // deficit = 8000L -> 10000L tanker
        verify(notificationService, atLeastOnce()).createAndSend(eq(2L), eq(apartment), any(), any(), any(), eq("CRITICAL"), any());
    }

    @Test
    void zeroConsumptionHandledWithoutDivisionByZero() {
        WaterConsumptionRecord rec = new WaterConsumptionRecord();
        rec.setHourlyRateLitres(BigDecimal.ZERO);
        when(consumptionRepository.findTop20ByApartmentIdOrderByPeriodEndDesc(1L)).thenReturn(List.of(rec));

        PredictionDto dto = service.calculateAndSavePrediction(1L, false);

        assertEquals(new BigDecimal("999.00"), dto.estimatedHoursRemaining());
        assertEquals(RiskLevel.NORMAL, dto.riskLevel());
        assertNull(dto.estimatedDepletionTime());
        assertFalse(dto.immediateBookingRecommended());
    }

    @Test
    void insufficientHistoricalDataFallsBackToResidentDefaultConsumption() {
        when(consumptionRepository.findTop20ByApartmentIdOrderByPeriodEndDesc(1L)).thenReturn(List.of());
        tank.setCurrentLevelLitres(new BigDecimal("6000.00"));

        PredictionDto dto = service.calculateAndSavePrediction(1L, false);

        // 100 residents * 6.0 L/hr = 600 L/hr -> 6000 / 600 = 10.0 hours -> HIGH
        assertEquals(0, new BigDecimal("600.00").compareTo(dto.avgHourlyConsumption()));
        assertEquals(0, new BigDecimal("10.00").compareTo(dto.estimatedHoursRemaining()));
        assertEquals("LOW_DEFAULT_ESTIMATE", dto.confidenceIndicator());
        assertEquals(RiskLevel.HIGH, dto.riskLevel());
    }
}
