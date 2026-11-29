package com.platform.bookingsystem.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record QuoteRequest(

        @NotNull
        LocalDate checkIn,

        @NotNull
        LocalDate checkOut,

        @NotNull
        @Min(1)
        Integer guests,

        List<@Valid AddonSelection> addons

) {
    public record AddonSelection(
            @NotNull Long addonId,
            @NotNull @Min(1) @Max(50) Integer quantity
    ) {
    }
}
