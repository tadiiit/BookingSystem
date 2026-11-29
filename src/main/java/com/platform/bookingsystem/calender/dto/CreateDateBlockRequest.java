package com.platform.bookingsystem.calender.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateDateBlockRequest(

        @NotNull
        Long websiteId,

        @NotNull
        LocalDate startDate,

        @NotNull
        LocalDate endDate,

        @Size(max = 500)
        String reason

) {
}
