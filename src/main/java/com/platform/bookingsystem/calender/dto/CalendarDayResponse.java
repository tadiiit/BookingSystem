package com.platform.bookingsystem.calender.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalendarDayResponse(
        LocalDate date,
        String status,
        BigDecimal pricePerNight
) {
}
