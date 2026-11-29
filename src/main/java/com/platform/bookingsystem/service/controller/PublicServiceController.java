package com.platform.bookingsystem.service.controller;

import com.platform.bookingsystem.service.dto.ServiceResponse;
import com.platform.bookingsystem.service.service.PublicServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/services")
@RequiredArgsConstructor
public class PublicServiceController {

    private final PublicServiceService publicServiceService;

    @GetMapping
    public List<ServiceResponse> getServices(
            @RequestHeader("X-API-KEY") String apiKey) {

        return publicServiceService.getWebsiteServices(apiKey);
    }

    @GetMapping("/{id}")
    public ServiceResponse getService(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable Long id
    ) {
        return publicServiceService.getService(apiKey, id);
    }
}
