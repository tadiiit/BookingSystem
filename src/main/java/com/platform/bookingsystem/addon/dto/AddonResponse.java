package com.platform.bookingsystem.addon.dto;

import java.math.BigDecimal;

public record AddonResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        boolean active
) {
}
