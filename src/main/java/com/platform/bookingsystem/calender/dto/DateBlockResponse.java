package com.platform.bookingsystem.calender.dto;

import java.time.LocalDate;

public record DateBlockResponse (

    Long id,
    Long stayId,
    LocalDate startDate,
    LocalDate endDate,
    String reason
){}
