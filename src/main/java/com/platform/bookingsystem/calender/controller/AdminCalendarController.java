package com.platform.bookingsystem.calender.controller;

import com.platform.bookingsystem.calender.dto.CreateDateBlockRequest;
import com.platform.bookingsystem.calender.dto.DateBlockResponse;
import com.platform.bookingsystem.calender.service.CalendarService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('STORE_ADMIN', 'ADMIN', 'STORE_EMPLOYEE')")
public class AdminCalendarController {

    private final CalendarService calendarService;

    public AdminCalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/calendar")
    public List<DateBlockResponse> getCalendar(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return calendarService.getOwnerCalendar(
                principal.getUsername(), from, to
        );
    }

    @PostMapping("/stays/{stayId}/calendar/blocks")
    public DateBlockResponse createBlock(
            @PathVariable Long stayId,
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody CreateDateBlockRequest request
    ) {
        return calendarService.createBlock(
                stayId, principal.getUsername(), request
        );
    }

    @DeleteMapping("/calendar/blocks/{blockId}")
    public void deleteBlock(
            @PathVariable Long blockId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        calendarService.deleteBlock(
                blockId, principal.getUsername()
        );
    }
}
