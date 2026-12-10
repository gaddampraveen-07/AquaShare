package com.aquashare.dto.response;

import com.aquashare.enums.ApprovalStatus;
import com.aquashare.enums.BookingPriority;
import com.aquashare.enums.BookingStatus;
import com.aquashare.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class BookingResponses {
    private BookingResponses() {}

    public record TankerDto(
            Long id,
            Long supplierId,
            String registrationNumber,
            int capacityLitres,
            BigDecimal pricePerTrip,
            String status,
            boolean underMaintenance
    ) {}

    public record SupplierDto(
            Long id,
            String businessName,
            String licenseNumber,
            String gstNumber,
            String address,
            String serviceAreas,
            BigDecimal latitude,
            BigDecimal longitude,
            BigDecimal basePricePer1000l,
            BigDecimal emergencySurchargePct,
            int avgDeliveryMinutes,
            BigDecimal rating,
            int totalRatings,
            ApprovalStatus approvalStatus,
            boolean available,
            List<TankerDto> tankers
    ) {}

    public record TankerRecommendationDto(
            Long supplierId,
            String businessName,
            Long tankerId,
            String tankerRegistration,
            int capacityLitres,
            BigDecimal tripPrice,
            double distanceKm,
            int estimatedDeliveryMinutes,
            BigDecimal rating,
            double allocationScore,
            String recommendationReason
    ) {}

    public record DriverDto(
            Long id,
            Long userId,
            Long supplierId,
            String fullName,
            String email,
            String mobileNumber,
            String licenseNumber,
            Long vehicleAssignedId,
            String vehicleRegistration,
            boolean available,
            BigDecimal currentLatitude,
            BigDecimal currentLongitude,
            String locationSource,
            Instant lastLocationAt
    ) {}

    public record BookingStatusHistoryDto(
            Long id,
            BookingStatus previousStatus,
            BookingStatus newStatus,
            String changedByName,
            String remarks,
            Instant changedAt
    ) {}

    public record BookingDto(
            Long id,
            String bookingCode,
            Long apartmentId,
            String apartmentName,
            Long supplierId,
            String supplierName,
            Long tankerId,
            String tankerRegistration,
            Long driverId,
            String driverName,
            String driverPhone,
            BigDecimal driverLatitude,
            BigDecimal driverLongitude,
            String driverLocationSource,
            int requestedQuantityLitres,
            Integer actualDeliveredLitres,
            BigDecimal totalPrice,
            BookingPriority priority,
            BigDecimal priorityScore,
            BookingStatus status,
            PaymentStatus paymentStatus,
            Instant scheduledDeliveryTime,
            Instant dispatchedAt,
            Instant arrivedAt,
            Instant deliveredAt,
            String deliveryAddress,
            String contactPhone,
            String notes,
            String cancellationReason,
            boolean otpGenerated,
            boolean otpVerified,
            String receiptNumber,
            List<BookingStatusHistoryDto> statusHistory,
            Instant createdAt
    ) {}

    public record OtpGenerationDto(
            Long bookingId,
            String bookingCode,
            String otp,
            Instant expiresAt,
            String message
    ) {}

    public record DeliveryVerificationResultDto(
            Long bookingId,
            String bookingCode,
            BookingStatus status,
            int actualDeliveredLitres,
            String receiptNumber,
            String expenseCode,
            BigDecimal updatedApartmentWaterLitres,
            String discrepancyNotes,
            Instant verifiedAt
    ) {}

    public record SupplierDashboardDto(
            SupplierDto supplier,
            long totalTankers,
            long availableTankers,
            long activeBookings,
            long pendingRequests,
            long completedDeliveries,
            long cancelledBookings,
            long emergencyRequests,
            BigDecimal totalRevenue,
            BigDecimal averageRating
    ) {}
}
