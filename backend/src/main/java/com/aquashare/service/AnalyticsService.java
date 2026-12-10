package com.aquashare.service;

import com.aquashare.entity.*;
import com.aquashare.enums.BookingPriority;
import com.aquashare.enums.BookingStatus;
import com.aquashare.enums.RoleName;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AnalyticsService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(IST);
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM").withZone(IST);

    private final WaterConsumptionRecordRepository consumptionRepository;
    private final ExpenseRepository expenseRepository;
    private final TankerBookingRepository bookingRepository;
    private final TankerSupplierRepository supplierRepository;
    private final SharedOrderRepository sharedOrderRepository;
    private final ApartmentRepository apartmentRepository;
    private final AccessControlService accessControlService;
    private final SecurityUtils securityUtils;

    public AnalyticsService(WaterConsumptionRecordRepository consumptionRepository,
                            ExpenseRepository expenseRepository,
                            TankerBookingRepository bookingRepository,
                            TankerSupplierRepository supplierRepository,
                            SharedOrderRepository sharedOrderRepository,
                            ApartmentRepository apartmentRepository,
                            AccessControlService accessControlService,
                            SecurityUtils securityUtils) {
        this.consumptionRepository = consumptionRepository;
        this.expenseRepository = expenseRepository;
        this.bookingRepository = bookingRepository;
        this.supplierRepository = supplierRepository;
        this.sharedOrderRepository = sharedOrderRepository;
        this.apartmentRepository = apartmentRepository;
        this.accessControlService = accessControlService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getConsumptionAnalytics(Long apartmentId, Instant start, Instant end) {
        Instant[] range = resolveRange(start, end);
        List<WaterConsumptionRecord> records;
        int totalResidents = 1;
        if (apartmentId != null) {
            Apartment apt = accessControlService.requireApartmentMemberOrAdmin(apartmentId);
            totalResidents = Math.max(1, apt.getResidentCount());
            records = consumptionRepository.findByApartmentIdAndPeriodEndBetweenOrderByPeriodEndAsc(
                    apartmentId, range[0], range[1]);
        } else {
            records = consumptionRepository.findByPeriodEndBetweenOrderByPeriodEndAsc(range[0], range[1]);
            totalResidents = Math.max(1, apartmentRepository.findAll().stream().mapToInt(Apartment::getResidentCount).sum());
        }

        Map<String, BigDecimal> dailyConsumption = new TreeMap<>();
        BigDecimal totalConsumed = BigDecimal.ZERO;
        BigDecimal totalMunicipal = BigDecimal.ZERO;
        BigDecimal totalTanker = BigDecimal.ZERO;

        for (WaterConsumptionRecord r : records) {
            String day = DAY_FMT.format(r.getPeriodEnd());
            dailyConsumption.merge(day, r.getConsumedLitres(), BigDecimal::add);
            totalConsumed = totalConsumed.add(r.getConsumedLitres());
            totalMunicipal = totalMunicipal.add(r.getMunicipalInputLitres());
            totalTanker = totalTanker.add(r.getTankerInputLitres());
        }

        List<Map<String, Object>> dailySeries = dailyConsumption.entrySet().stream()
                .map(e -> Map.<String, Object>of("date", e.getKey(), "litres", e.getValue()))
                .toList();

        List<Map<String, Object>> sourceDistribution = List.of(
                Map.of("source", "Municipal Supply", "litres", totalMunicipal),
                Map.of("source", "Water Tanker", "litres", totalTanker)
        );

        BigDecimal perResident = totalConsumed.divide(BigDecimal.valueOf(totalResidents), 2, RoundingMode.HALF_UP);

        return Map.of(
                "dailySeries", dailySeries,
                "sourceDistribution", sourceDistribution,
                "totalConsumedLitres", totalConsumed,
                "totalMunicipalLitres", totalMunicipal,
                "totalTankerLitres", totalTanker,
                "consumptionPerResidentLitres", perResident
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getExpenseAnalytics(Long apartmentId, Instant start, Instant end) {
        Instant[] range = resolveRange(start, end);
        List<Expense> expenses;
        if (apartmentId != null) {
            accessControlService.requireApartmentMemberOrAdmin(apartmentId);
            expenses = expenseRepository.findByApartmentIdAndExpenseDateBetweenOrderByExpenseDateAsc(
                    apartmentId, range[0], range[1]);
        } else {
            expenses = expenseRepository.findByExpenseDateBetweenOrderByExpenseDateAsc(range[0], range[1]);
        }

        Map<String, BigDecimal> monthlyTotals = new TreeMap<>();
        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        BigDecimal grandTotal = BigDecimal.ZERO;

        for (Expense e : expenses) {
            String month = MONTH_FMT.format(e.getExpenseDate());
            monthlyTotals.merge(month, e.getAmount(), BigDecimal::add);
            categoryTotals.merge(e.getCategory().name(), e.getAmount(), BigDecimal::add);
            grandTotal = grandTotal.add(e.getAmount());
        }

        List<Map<String, Object>> monthlySeries = monthlyTotals.entrySet().stream()
                .map(e -> Map.<String, Object>of("month", e.getKey(), "amount", e.getValue()))
                .toList();

        List<Map<String, Object>> byCategory = categoryTotals.entrySet().stream()
                .map(e -> Map.<String, Object>of("category", e.getKey(), "amount", e.getValue()))
                .toList();

        return Map.of(
                "monthlySeries", monthlySeries,
                "byCategory", byCategory,
                "totalExpenditure", grandTotal,
                "expenseCount", expenses.size()
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getBookingAnalytics(Long apartmentId, Instant start, Instant end) {
        Instant[] range = resolveRange(start, end);
        if (apartmentId != null) {
            accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        }

        List<TankerBooking> all = bookingRepository.findAll().stream()
                .filter(b -> apartmentId == null || b.getApartment().getId().equals(apartmentId))
                .filter(b -> !b.getCreatedAt().isBefore(range[0]) && !b.getCreatedAt().isAfter(range[1]))
                .toList();

        long emergencyCount = all.stream().filter(b -> b.getPriority() == BookingPriority.EMERGENCY).count();
        long deliveredCount = all.stream().filter(b -> b.getStatus() == BookingStatus.DELIVERED).count();
        long cancelledCount = all.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();

        double avgDeliveryMins = all.stream()
                .filter(b -> b.getStatus() == BookingStatus.DELIVERED && b.getDeliveredAt() != null)
                .mapToLong(b -> Math.max(15, Duration.between(b.getCreatedAt(), b.getDeliveredAt()).toMinutes()))
                .average()
                .orElse(0.0);

        BigDecimal sharedSavings = sharedOrderRepository.findAll().stream()
                .filter(s -> apartmentId == null || s.getParticipants().stream().anyMatch(p -> p.getApartment().getId().equals(apartmentId)))
                .map(s -> s.getIndividualSoloCostSum().subtract(s.getEstimatedTotalCost()).max(BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        for (TankerBooking b : all) {
            statusBreakdown.merge(b.getStatus().name(), 1L, Long::sum);
        }

        return Map.of(
                "totalBookings", all.size(),
                "emergencyBookings", emergencyCount,
                "deliveredBookings", deliveredCount,
                "cancelledBookings", cancelledCount,
                "averageDeliveryMinutes", Math.round(avgDeliveryMins * 10.0) / 10.0,
                "sharedOrderSavings", sharedSavings,
                "statusBreakdown", statusBreakdown
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSupplierPerformance() {
        List<TankerSupplier> suppliers = supplierRepository.findAll();
        List<TankerBooking> allBookings = bookingRepository.findAll();

        return suppliers.stream().map(s -> {
            List<TankerBooking> supBookings = allBookings.stream()
                    .filter(b -> b.getSupplier().getId().equals(s.getId()))
                    .toList();
            long completed = supBookings.stream().filter(b -> b.getStatus() == BookingStatus.DELIVERED).count();
            BigDecimal revenue = supBookings.stream()
                    .filter(b -> b.getStatus() == BookingStatus.DELIVERED)
                    .map(TankerBooking::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return Map.<String, Object>of(
                    "supplierId", s.getId(),
                    "businessName", s.getBusinessName(),
                    "rating", s.getRating(),
                    "totalBookings", supBookings.size(),
                    "completedDeliveries", completed,
                    "avgDeliveryMinutes", s.getAvgDeliveryMinutes(),
                    "totalRevenue", revenue
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public String exportExpensesCsv(Long apartmentId) {
        List<Expense> expenses;
        if (apartmentId != null) {
            accessControlService.requireApartmentMemberOrAdmin(apartmentId);
            expenses = expenseRepository.findByApartmentIdOrderByExpenseDateDesc(
                    apartmentId, org.springframework.data.domain.Pageable.unpaged()).getContent();
        } else if (securityUtils.hasRole(RoleName.ADMIN.name())) {
            expenses = expenseRepository.findAll();
        } else {
            throw new com.aquashare.exception.ForbiddenException("apartmentId is required");
        }

        StringBuilder sb = new StringBuilder("ExpenseCode,Apartment,Category,Amount,PaymentStatus,TransactionRef,Date\n");
        for (Expense e : expenses) {
            sb.append(escapeCsv(e.getExpenseCode())).append(',')
              .append(escapeCsv(e.getApartment().getName())).append(',')
              .append(e.getCategory().name()).append(',')
              .append(e.getAmount()).append(',')
              .append(e.getPaymentStatus().name()).append(',')
              .append(escapeCsv(e.getTransactionReference())).append(',')
              .append(DAY_FMT.format(e.getExpenseDate())).append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        String clean = val.replace("\"", "\"\"");
        return "\"" + clean + "\"";
    }

    private Instant[] resolveRange(Instant start, Instant end) {
        Instant effectiveEnd = end != null ? end : Instant.now();
        Instant effectiveStart = start != null ? start : effectiveEnd.minus(30, ChronoUnit.DAYS);
        return new Instant[]{effectiveStart, effectiveEnd};
    }
}
