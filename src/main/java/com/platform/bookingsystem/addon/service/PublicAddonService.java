package com.platform.bookingsystem.addon.service;

import com.platform.bookingsystem.addon.dto.AddonResponse;
import com.platform.bookingsystem.addon.entity.Addon;
import com.platform.bookingsystem.addon.repository.AddonRepository;
import com.platform.bookingsystem.website.entity.Website;
import com.platform.bookingsystem.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PublicAddonService {

    private final WebsiteRepository websiteRepository;
    private final AddonRepository addonRepository;

    @Transactional(readOnly = true)
    public List<AddonResponse> getWebsiteAddons(String apiKey) {

        Website website = websiteRepository
                .findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Invalid or inactive website"));

        if (!website.getOwner().isEnabled()
                || !website.getOwner().isEmailVerified()) {
            throw new AccessDeniedException(
                    "Website owner account is not verified");
        }

        return addonRepository
                .findAllByOwner_IdAndActiveTrue(
                        website.getOwner().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AddonResponse toResponse(Addon addon) {

        return new AddonResponse(
                addon.getId(),
                addon.getName(),
                addon.getDescription(),
                addon.getPrice(),
                addon.isActive()
        );
    }

    @Transactional(readOnly = true)
    public AddonResponse getAddon(String apiKey, Long addonId) {

        Website website = websiteRepository
                .findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid API key"
                ));

        Addon addon = addonRepository
                .findByIdAndOwner_IdAndActiveTrue(
                        addonId, website.getOwner().getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Add-on not found"
                ));

        return toResponse(addon);
    }
}
