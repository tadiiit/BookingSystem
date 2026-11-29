package com.platform.bookingsystem.calender.controller;

import com.platform.bookingsystem.calender.dto.CalendarResponse;
import com.platform.bookingsystem.calender.service.CalendarService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/public/stays/{stayId}")
public class PublicCalendarController {

    private final CalendarService calendarService;

    public PublicCalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/calendar")
    public CalendarResponse getCalendar(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable Long stayId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return calendarService.getPublicCalendar(
                apiKey, stayId, from, to
        );
    }

    @GetMapping("/availability")
    public boolean checkAvailability(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable Long stayId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkIn,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkOut
    ) {
        return calendarService.checkAvailability(
                apiKey, stayId, checkIn, checkOut
        );
    }
}
