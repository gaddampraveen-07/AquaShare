package com.aquashare.dto.request;

import com.aquashare.enums.RoleName;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RegisterRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120)
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be a valid 10-digit Indian mobile number")
        String mobileNumber,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        String password,

        @NotNull(message = "Role is required")
        RoleName role,

        // Resident registration via apartment invitation code
        String invitationCode,
        String blockName,
        String flatNumber,
        Integer familyMembers,

        // Supplier registration fields
        String businessName,
        String licenseNumber,
        String gstNumber,
        String address,
        String serviceAreas,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal basePricePer1000l
) {}
