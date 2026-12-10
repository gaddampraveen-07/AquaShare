package com.aquashare.service;

import com.aquashare.dto.request.ApartmentRequests.*;
import com.aquashare.dto.response.ApartmentResponses.*;
import com.aquashare.entity.*;
import com.aquashare.exception.BadRequestException;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class WaterTankService {

    private final WaterTankRepository tankRepository;
    private final WaterLevelReadingRepository readingRepository;
    private final WaterConsumptionRecordRepository consumptionRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final WaterPredictionService predictionService;
    private final SecurityUtils securityUtils;

    public WaterTankService(WaterTankRepository tankRepository,
                            WaterLevelReadingRepository readingRepository,
                            WaterConsumptionRecordRepository consumptionRepository,
                            UserRepository userRepository,
                            AccessControlService accessControlService,
                            WaterPredictionService predictionService,
                            SecurityUtils securityUtils) {
        this.tankRepository = tankRepository;
        this.readingRepository = readingRepository;
        this.consumptionRepository = consumptionRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.predictionService = predictionService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public WaterTankDto addTank(Long apartmentId, CreateTankRequest req) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(apartmentId);
        if (req.currentLevelLitres().compareTo(req.capacityLitres()) > 0) {
            throw new BadRequestException("Current water level cannot exceed maximum tank capacity");
        }
        if (req.minThresholdLitres().compareTo(req.capacityLitres()) > 0) {
            throw new BadRequestException("Minimum threshold cannot exceed maximum tank capacity");
        }

        WaterTank tank = new WaterTank();
        tank.setApartment(apt);
        tank.setTankName(req.tankName().trim());
        tank.setTankType(req.tankType().trim().toUpperCase());
        tank.setCapacityLitres(req.capacityLitres());
        tank.setCurrentLevelLitres(req.currentLevelLitres());
        tank.setMinThresholdLitres(req.minThresholdLitres());
        tank.setLastReadingAt(Instant.now());
        tank = tankRepository.save(tank);

        return toTankDto(tank);
    }

    @Transactional(readOnly = true)
    public List<WaterTankDto> getTanks(Long apartmentId) {
        accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        return tankRepository.findByApartmentId(apartmentId).stream()
                .map(WaterTankService::toTankDto)
                .toList();
    }

    @Transactional
    public WaterTankDto updateMaintenance(Long tankId, TankMaintenanceRequest req) {
        WaterTank tank = tankRepository.findById(tankId)
                .orElseThrow(() -> new ResourceNotFoundException("Water tank not found"));
        accessControlService.requireApartmentManagerOrAdmin(tank.getApartment().getId());
        tank.setUnderMaintenance(req.underMaintenance());
        tank.setMaintenanceNotes(req.maintenanceNotes());
        return toTankDto(tankRepository.save(tank));
    }

    @Transactional
    public WaterReadingDto recordReading(Long tankId, RecordReadingRequest req) {
        WaterTank tank = tankRepository.findByIdWithLock(tankId)
                .orElseThrow(() -> new ResourceNotFoundException("Water tank not found"));
        accessControlService.requireApartmentManagerOrAdmin(tank.getApartment().getId());

        if (req.levelLitres().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Water level cannot fall below zero");
        }
        if (req.levelLitres().compareTo(tank.getCapacityLitres()) > 0) {
            throw new BadRequestException("Water level cannot exceed tank capacity (" + tank.getCapacityLitres() + " L)");
        }

        Instant readingTime = req.recordedAt() != null ? req.recordedAt() : Instant.now();
        Instant previousTime = tank.getLastReadingAt() != null
                ? tank.getLastReadingAt()
                : readingTime.minusSeconds(3600);

        BigDecimal municipal = req.municipalSupplyLitres() != null ? req.municipalSupplyLitres() : BigDecimal.ZERO;
        BigDecimal tanker = req.tankerSupplyLitres() != null ? req.tankerSupplyLitres() : BigDecimal.ZERO;
        BigDecimal consumption = req.consumptionLitres();
        if (consumption == null) {
            BigDecimal netDrop = tank.getCurrentLevelLitres().add(municipal).add(tanker).subtract(req.levelLitres());
            consumption = netDrop.max(BigDecimal.ZERO);
        }

        User recorder = userRepository.findById(securityUtils.getCurrentUserId()).orElse(null);

        WaterLevelReading reading = new WaterLevelReading();
        reading.setTank(tank);
        reading.setApartment(tank.getApartment());
        reading.setLevelLitres(req.levelLitres());
        reading.setConsumptionLitres(consumption);
        reading.setMunicipalSupplyLitres(municipal);
        reading.setTankerSupplyLitres(tanker);
        reading.setSourceType(req.sourceType() != null && !req.sourceType().isBlank()
                ? req.sourceType().trim().toUpperCase() : "MANUAL");
        reading.setNotes(req.notes());
        reading.setRecordedBy(recorder);
        reading.setRecordedAt(readingTime);
        reading = readingRepository.save(reading);

        // Record consumption interval if > 0 or supply added
        if (consumption.compareTo(BigDecimal.ZERO) > 0 || municipal.compareTo(BigDecimal.ZERO) > 0 || tanker.compareTo(BigDecimal.ZERO) > 0) {
            long minutes = Math.max(15, Duration.between(previousTime, readingTime).toMinutes());
            BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
            BigDecimal hourlyRate = consumption.divide(hours, 2, RoundingMode.HALF_UP);

            WaterConsumptionRecord rec = new WaterConsumptionRecord();
            rec.setApartment(tank.getApartment());
            rec.setTank(tank);
            rec.setPeriodStart(previousTime.isBefore(readingTime) ? previousTime : readingTime.minusSeconds(3600));
            rec.setPeriodEnd(readingTime);
            rec.setConsumedLitres(consumption);
            rec.setHourlyRateLitres(hourlyRate);
            rec.setMunicipalInputLitres(municipal);
            rec.setTankerInputLitres(tanker);
            consumptionRepository.save(rec);
        }

        tank.setCurrentLevelLitres(req.levelLitres());
        tank.setLastReadingAt(readingTime);
        tankRepository.save(tank);

        // Recalculate prediction and fire alerts if risk changed
        predictionService.calculateAndSavePrediction(tank.getApartment().getId(), true);

        return toReadingDto(reading);
    }

    @Transactional(readOnly = true)
    public Page<WaterReadingDto> getReadings(Long tankId, Pageable pageable) {
        WaterTank tank = tankRepository.findById(tankId)
                .orElseThrow(() -> new ResourceNotFoundException("Water tank not found"));
        accessControlService.requireApartmentMemberOrAdmin(tank.getApartment().getId());
        return readingRepository.findByTankIdOrderByRecordedAtDesc(tankId, pageable)
                .map(this::toReadingDto);
    }

    @Transactional(readOnly = true)
    public List<ConsumptionRecordDto> getConsumptionHistory(Long apartmentId, Instant start, Instant end) {
        accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        Instant effectiveEnd = end != null ? end : Instant.now();
        Instant effectiveStart = start != null ? start : effectiveEnd.minusSeconds(30L * 24 * 3600);
        return consumptionRepository
                .findByApartmentIdAndPeriodEndBetweenOrderByPeriodEndAsc(apartmentId, effectiveStart, effectiveEnd)
                .stream()
                .map(c -> new ConsumptionRecordDto(
                        c.getId(),
                        c.getApartment().getId(),
                        c.getTank() != null ? c.getTank().getId() : null,
                        c.getPeriodStart(),
                        c.getPeriodEnd(),
                        c.getConsumedLitres(),
                        c.getHourlyRateLitres(),
                        c.getMunicipalInputLitres(),
                        c.getTankerInputLitres()))
                .toList();
    }

    public static WaterTankDto toTankDto(WaterTank t) {
        double pct = t.getCapacityLitres().compareTo(BigDecimal.ZERO) > 0
                ? t.getCurrentLevelLitres().multiply(BigDecimal.valueOf(100))
                .divide(t.getCapacityLitres(), 2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;
        return new WaterTankDto(
                t.getId(),
                t.getApartment().getId(),
                t.getTankName(),
                t.getTankType(),
                t.getCapacityLitres(),
                t.getCurrentLevelLitres(),
                t.getMinThresholdLitres(),
                pct,
                t.isUnderMaintenance(),
                t.getMaintenanceNotes(),
                t.getLastReadingAt()
        );
    }

    private WaterReadingDto toReadingDto(WaterLevelReading r) {
        return new WaterReadingDto(
                r.getId(),
                r.getTank().getId(),
                r.getTank().getTankName(),
                r.getLevelLitres(),
                r.getConsumptionLitres(),
                r.getMunicipalSupplyLitres(),
                r.getTankerSupplyLitres(),
                r.getSourceType(),
                r.getNotes(),
                r.getRecordedAt()
        );
    }
}
