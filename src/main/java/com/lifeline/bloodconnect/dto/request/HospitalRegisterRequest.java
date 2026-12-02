package com.lifeline.bloodconnect.dto.request;

import jakarta.validation.constraints.*;

public record HospitalRegisterRequest(
        @NotBlank
        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone must be a valid 10-digit Indian mobile number")
        String phone,

        @NotBlank @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
        String password,

        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String city,
        @Size(max = 255) String address,

        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude
) {}