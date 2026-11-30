package com.platform.bookingsystem.enquiry.controller;

import com.platform.bookingsystem.enquiry.request.EnquiryResponse;
import com.platform.bookingsystem.enquiry.request.UpdateEnquiryStatusRequest;
import com.platform.bookingsystem.enquiry.service.EnquiryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/enquiries")
@PreAuthorize("hasAnyRole('STORE_ADMIN', 'ADMIN', 'STORE_EMPLOYEE')")
public class AdminEnquiryController {

    private final EnquiryService enquiryService;

    public AdminEnquiryController(EnquiryService enquiryService) {
        this.enquiryService = enquiryService;
    }

    @GetMapping
    public List<EnquiryResponse> getMyEnquiries(
            @AuthenticationPrincipal UserDetails principal
    ) {
        return enquiryService.getMyEnquiries(principal.getUsername());
    }

    @GetMapping("/{id}")
    public EnquiryResponse getEnquiry(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return enquiryService.getEnquiry(id, principal.getUsername());
    }

    @PatchMapping("/{id}")
    public EnquiryResponse updateEnquiry(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEnquiryStatusRequest request,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return enquiryService.updateEnquiryStatus(
                id,
                principal.getUsername(),
                request
        );
    }
}
