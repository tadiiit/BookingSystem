package com.platform.bookingsystem.calender.dto;

import java.util.List;

public record CalendarResponse(
        Long stayId,
        String stayName,
        List<CalendarDayResponse> days
) {
}
