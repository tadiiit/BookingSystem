package com.platform.bookingsystem.enquiry.controller;

import com.platform.bookingsystem.enquiry.request.CreateEnquiryRequest;
import com.platform.bookingsystem.enquiry.request.EnquiryResponse;
import com.platform.bookingsystem.enquiry.service.EnquiryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/enquiries")
public class PublicEnquiryController {

    private final EnquiryService enquiryService;

    public PublicEnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnquiryResponse createEnquiry(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody CreateEnquiryRequest request
    ) {
        return enquiryService.createEnquiry(apiKey, request);
    }
}
