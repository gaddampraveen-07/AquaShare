package com.aquashare.controller;

import com.aquashare.service.AnalyticsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/consumption")
    public ResponseEntity<Map<String, Object>> getConsumption(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        return ResponseEntity.ok(analyticsService.getConsumptionAnalytics(apartmentId, start, end));
    }

    @GetMapping("/expenses")
    public ResponseEntity<Map<String, Object>> getExpenses(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        return ResponseEntity.ok(analyticsService.getExpenseAnalytics(apartmentId, start, end));
    }

    @GetMapping("/bookings")
    public ResponseEntity<Map<String, Object>> getBookings(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        return ResponseEntity.ok(analyticsService.getBookingAnalytics(apartmentId, start, end));
    }

    @GetMapping("/supplier-performance")
    public ResponseEntity<List<Map<String, Object>>> getSupplierPerformance() {
        return ResponseEntity.ok(analyticsService.getSupplierPerformance());
    }

    @GetMapping("/export-csv")
    public ResponseEntity<String> exportCsv(@RequestParam(required = false) Long apartmentId) {
        String csv = analyticsService.exportExpensesCsv(apartmentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=aquashare-expenses-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
