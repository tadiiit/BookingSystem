package com.platform.bookingsystem.website.controller;


import com.platform.bookingsystem.website.dto.CreateWebsiteRequest;
import com.platform.bookingsystem.website.dto.WebsiteResponse;
import com.platform.bookingsystem.website.service.WebsiteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform-admin/websites")
@RequiredArgsConstructor
public class PlatformAdminWebsiteController {

    private final WebsiteService websiteService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN', 'STORE_ADMIN')")
    public ResponseEntity<WebsiteResponse> createWebsite(
            @Valid @RequestBody CreateWebsiteRequest request
    ) {

        WebsiteResponse response =
                websiteService.createWebsite(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
