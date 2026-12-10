package com.aquashare.dto.request;

import com.aquashare.enums.BookingStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class BookingRequests {
    private BookingRequests() {}

    public record CreateBookingRequest(
            @NotNull Long apartmentId,
            @NotNull Long supplierId,
            @NotNull Long tankerId,
            @Min(1000) int requestedQuantityLitres,
            @NotNull Instant scheduledDeliveryTime,
            String notes
    ) {}

    public record UpdateBookingStatusRequest(
            @NotNull BookingStatus status,
            String remarks
    ) {}

    public record CancelBookingRequest(
            @NotBlank String reason
    ) {}

    public record AssignDriverRequest(
            @NotNull Long driverId
    ) {}

    public record CreateTankerRequest(
            @NotBlank String registrationNumber,
            @Min(2000) int capacityLitres,
            @NotNull @DecimalMin("100.00") BigDecimal pricePerTrip
    ) {}

    public record UpdateTankerRequest(
            @Min(2000) int capacityLitres,
            @NotNull @DecimalMin("100.00") BigDecimal pricePerTrip,
            @NotBlank String status,
            boolean underMaintenance
    ) {}

    public record CreateDriverRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^[6-9]\\d{9}$") String mobileNumber,
            @NotBlank @Size(min = 8, max = 64) String password,
            @NotBlank String licenseNumber,
            Long vehicleAssignedId
    ) {}

    public record UpdateDriverLocationRequest(
            @NotNull BigDecimal latitude,
            @NotNull BigDecimal longitude,
            @NotBlank String locationSource
    ) {}

    public record VerifyOtpRequest(
            @NotBlank @Pattern(regexp = "^\\d{6}$", message = "OTP must be 6 digits") String otp,
            @NotNull @Min(100) Integer actualDeliveredLitres,
            String discrepancyNotes,
            String proofReference
    ) {}

    public record SubmitFeedbackRequest(
            @NotNull Long bookingId,
            @Min(1) @Max(5) int rating,
            String comments
    ) {}
}
