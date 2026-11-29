package com.platform.bookingsystem.booking.controller;

import com.platform.bookingsystem.booking.dto.QuoteRequest;
import com.platform.bookingsystem.booking.dto.QuoteResponse;
import com.platform.bookingsystem.booking.service.BookingPricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/stays/{stayId}")
public class PublicQuoteController {

    private final BookingPricingService pricingService;

    public PublicQuoteController(BookingPricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/quote")
    public QuoteResponse calculateQuote(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable Long stayId,
            @Valid @RequestBody QuoteRequest request
    ) {
        return pricingService.calculateQuote(
                apiKey, stayId, request
        );
    }
}
