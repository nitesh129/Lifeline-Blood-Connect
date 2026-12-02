package com.lifeline.bloodconnect.dto.request;

import jakarta.validation.constraints.*;

public record DonorUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String city,
        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        @NotNull Boolean available
) {}