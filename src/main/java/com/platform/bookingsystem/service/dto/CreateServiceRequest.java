package com.platform.bookingsystem.service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateServiceRequest(
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @Min(1) Integer durationMinutes
) {}