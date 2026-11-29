package com.platform.bookingsystem.website.service;

import com.platform.bookingsystem.stay.dto.StayResponse;
import com.platform.bookingsystem.stay.entity.Stay;
import com.platform.bookingsystem.stay.repository.StayRepository;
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
public class PublicStayService {

    private final WebsiteRepository websiteRepository;
    private final StayRepository stayRepository;

    @Transactional(readOnly = true)
    public List<StayResponse> getWebsiteStays(String apiKey) {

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

        Long ownerId = website.getOwner().getId();

        return stayRepository
                .findAllByOwner_IdAndActiveTrue(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private StayResponse toResponse(Stay stay) {

        return new StayResponse(
                stay.getId(),
                stay.getName(),
                stay.getDescription(),
                stay.getAddress(),
                stay.getCity(),
                stay.getCountry(),
                stay.getPricePerNight(),
                stay.getMaxGuests(),
                stay.isActive()
        );
    }

    @Transactional(readOnly = true)
    public StayResponse getStay(String apiKey, Long stayId) {

        Website website = websiteRepository
                .findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid website API key"
                ));

        Stay stay = stayRepository
                .findByIdAndOwner_IdAndActiveTrue(
                        stayId, website.getOwner().getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stay not found"
                ));

        return toResponse(stay);
    }
}
