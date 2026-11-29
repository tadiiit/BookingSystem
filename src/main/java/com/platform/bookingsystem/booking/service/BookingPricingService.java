package com.platform.bookingsystem.booking.service;

import java.time.temporal.ChronoUnit;

import com.platform.bookingsystem.addon.entity.Addon;
import com.platform.bookingsystem.addon.repository.AddonRepository;
import com.platform.bookingsystem.booking.dto.QuoteRequest;
import com.platform.bookingsystem.booking.dto.QuoteResponse;
import com.platform.bookingsystem.calender.service.CalendarService;
import com.platform.bookingsystem.stay.entity.Stay;
import com.platform.bookingsystem.stay.repository.StayRepository;
import com.platform.bookingsystem.website.entity.Website;
import com.platform.bookingsystem.website.repository.WebsiteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
@Transactional
public class BookingPricingService {

    private final WebsiteRepository websiteRepository;
    private final StayRepository stayRepository;
    private final AddonRepository addonRepository;
    private final CalendarService calendarService;

    public  BookingPricingService(
            WebsiteRepository websiteRepository,
            StayRepository stayRepository,
            AddonRepository addonRepository,
            CalendarService calendarService
    ) {
        this.websiteRepository = websiteRepository;
        this.stayRepository = stayRepository;
        this.addonRepository = addonRepository;
        this.calendarService = calendarService;
    }

    @Transactional(readOnly = true)
    public QuoteResponse calculateQuote(
            String apiKey,
            Long stayId,
            QuoteRequest request
    ) {

        Website website = websiteRepository
                .findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid API key"
                ));

        Stay stay = stayRepository
                .findByIdAndOwner_IdAndActiveTrue(
                        stayId, website.getOwner().getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Stay not found"
                ));

        if (!request.checkOut().isAfter(request.checkIn())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-out must be after check-in"
            );
        }

        if (request.checkIn().isBefore(java.time.LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-in cannot be in the past"
            );
        }

        if (request.guests() > stay.getMaxGuests()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Guest count exceeds the stay's maximum capacity"
            );
        }

        boolean available = calendarService.checkAvailability(
                apiKey,
                stayId,
                request.checkIn(),
                request.checkOut()
        );

        if (!available) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stay is not available for the selected dates"
            );
        }

        long nights = ChronoUnit.DAYS.between(
                request.checkIn(), request.checkOut()
        );

        BigDecimal accommodationAmount =
                stay.getPricePerNight()
                        .multiply(BigDecimal.valueOf(nights));

        BigDecimal addonAmount = BigDecimal.ZERO;

        if (request.addons() != null) {
            for (QuoteRequest.AddonSelection selection : request.addons()) {

                Addon addon = addonRepository
                        .findByIdAndOwner_IdAndActiveTrue(
                                selection.addonId(),
                                website.getOwner().getId()
                        )
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Add-on not found: " + selection.addonId()
                        ));

                BigDecimal lineTotal = addon.getPrice().multiply(
                        BigDecimal.valueOf(selection.quantity())
                );

                addonAmount = addonAmount.add(lineTotal);
            }
        }

        BigDecimal totalAmount =
                accommodationAmount.add(addonAmount);

        return new QuoteResponse(
                stay.getId(),
                stay.getName(),
                request.checkIn(),
                request.checkOut(),
                nights,
                request.guests(),
                accommodationAmount,
                addonAmount,
                totalAmount,
                "INR"
        );
    }
}
