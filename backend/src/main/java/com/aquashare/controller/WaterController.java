package com.aquashare.controller;

import com.aquashare.dto.request.ApartmentRequests.*;
import com.aquashare.dto.response.ApartmentResponses.*;
import com.aquashare.service.AccessControlService;
import com.aquashare.service.WaterPredictionService;
import com.aquashare.service.WaterTankService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WaterController {

    private final WaterTankService waterTankService;
    private final WaterPredictionService predictionService;
    private final AccessControlService accessControlService;

    public WaterController(WaterTankService waterTankService,
                           WaterPredictionService predictionService,
                           AccessControlService accessControlService) {
        this.waterTankService = waterTankService;
        this.predictionService = predictionService;
        this.accessControlService = accessControlService;
    }

    @PostMapping("/apartments/{id}/tanks")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<WaterTankDto> addTank(@PathVariable Long id,
                                                @Valid @RequestBody CreateTankRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(waterTankService.addTank(id, request));
    }

    @GetMapping("/apartments/{id}/tanks")
    public ResponseEntity<List<WaterTankDto>> getTanks(@PathVariable Long id) {
        return ResponseEntity.ok(waterTankService.getTanks(id));
    }

    @PutMapping("/tanks/{id}/maintenance")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<WaterTankDto> updateMaintenance(@PathVariable Long id,
                                                          @RequestBody TankMaintenanceRequest request) {
        return ResponseEntity.ok(waterTankService.updateMaintenance(id, request));
    }

    @PostMapping("/tanks/{id}/readings")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<WaterReadingDto> recordReading(@PathVariable Long id,
                                                         @Valid @RequestBody RecordReadingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(waterTankService.recordReading(id, request));
    }

    @GetMapping("/tanks/{id}/readings")
    public ResponseEntity<Page<WaterReadingDto>> getReadings(@PathVariable Long id, Pageable pageable) {
        return ResponseEntity.ok(waterTankService.getReadings(id, pageable));
    }

    @GetMapping("/apartments/{id}/consumption")
    public ResponseEntity<List<ConsumptionRecordDto>> getConsumption(
            @PathVariable Long id,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        return ResponseEntity.ok(waterTankService.getConsumptionHistory(id, start, end));
    }

    @GetMapping("/apartments/{id}/prediction")
    public ResponseEntity<PredictionDto> getPrediction(@PathVariable Long id) {
        accessControlService.requireApartmentMemberOrAdmin(id);
        return ResponseEntity.ok(predictionService.calculateAndSavePrediction(id, false));
    }

    @GetMapping("/apartments/{id}/predictions/history")
    public ResponseEntity<List<PredictionDto>> getPredictionHistory(@PathVariable Long id) {
        accessControlService.requireApartmentMemberOrAdmin(id);
        return ResponseEntity.ok(predictionService.getPredictionHistory(id));
    }
}
