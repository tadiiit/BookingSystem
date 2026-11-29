package com.platform.bookingsystem.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record QuoteResponse(
        Long stayId,
        String stayName,
        LocalDate checkIn,
        LocalDate checkOut,
        long nights,
        int guests,
        BigDecimal accommodationAmount,
        BigDecimal addonAmount,
        BigDecimal totalAmount,
        String currency
) {
}
