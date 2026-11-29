package com.platform.bookingsystem.stay.controller;

import com.platform.bookingsystem.stay.dto.StayResponse;
import com.platform.bookingsystem.website.service.PublicStayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/stays")
@RequiredArgsConstructor
public class PublicStayController {

    private final PublicStayService publicStayService;

    @GetMapping
    public List<StayResponse> getStays(
            @RequestHeader("X-API-KEY") String apiKey) {

        return publicStayService.getWebsiteStays(apiKey);
    }

    @GetMapping("/{id}")
    public StayResponse getStay(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable Long id
    ) {
        return publicStayService.getStay(apiKey, id);
    }
}
