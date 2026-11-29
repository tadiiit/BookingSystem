package com.platform.bookingsystem.stay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateStayRequest(

        @NotBlank String name,
        String description,
        @NotBlank String address,
        @NotBlank String city,
        @NotBlank String country,
        @NotNull @DecimalMin("0.0") BigDecimal pricePerNight,
        @NotNull @Min(1) Integer maxGuests

) {
}
