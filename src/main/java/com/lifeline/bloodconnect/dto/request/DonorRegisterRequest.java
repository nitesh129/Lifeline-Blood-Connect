package com.lifeline.bloodconnect.dto.request;

import com.lifeline.bloodconnect.entity.enums.BloodGroup;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record DonorRegisterRequest(
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone must be a valid 10-digit Indian mobile number")
        String phone,

        @NotBlank @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
        String password,

        @NotBlank @Size(max = 100) String name,
        @NotNull BloodGroup bloodGroup,
        @NotBlank @Size(max = 100) String city,

        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,

        @PastOrPresent LocalDate lastDonationDate
) {}