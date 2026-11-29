package com.platform.bookingsystem.stay.dto;

import java.math.BigDecimal;

public record StayResponse (
        Long id,
        String name,
        String description,
        String address,
        String city,
        String country,
        BigDecimal pricePerNight,
        Integer maxGuests,
        boolean active
) {
}
