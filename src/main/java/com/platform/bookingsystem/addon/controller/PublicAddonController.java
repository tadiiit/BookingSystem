package com.platform.bookingsystem.addon.controller;

import com.platform.bookingsystem.addon.dto.AddonResponse;
import com.platform.bookingsystem.addon.service.PublicAddonService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/addons")
@RequiredArgsConstructor
public class PublicAddonController {

    private final PublicAddonService publicAddonService;

    @GetMapping
    public List<AddonResponse> getAddons(
            @RequestHeader("X-API-KEY") String apiKey) {

        return publicAddonService.getWebsiteAddons(apiKey);
    }

    @GetMapping("/{id}")
    public AddonResponse getAddon(
            @RequestHeader("X-API-KEY") String apiKey,
            @PathVariable Long id
    ) {
        return publicAddonService.getAddon(apiKey, id);
    }
}