package com.platform.bookingsystem.service.service;

import com.platform.bookingsystem.service.dto.ServiceResponse;
import com.platform.bookingsystem.service.entity.ServiceEntity;
import com.platform.bookingsystem.service.repository.ServiceRepository;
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
public class PublicServiceService {

    private final WebsiteRepository websiteRepository;
    private final ServiceRepository serviceRepository;

    @Transactional(readOnly = true)
    public List<ServiceResponse> getWebsiteServices(String apiKey) {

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

        return serviceRepository
                .findAllByOwner_IdAndActiveTrue(
                        website.getOwner().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ServiceResponse toResponse(ServiceEntity service) {

        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getPrice(),
                service.getDurationMinutes(),
                service.isActive()
        );
    }

    //...................
    @Transactional(readOnly = true)
    public ServiceResponse getService(String apiKey, Long serviceId) {

        Website website = websiteRepository
                .findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid API key"
                ));

        ServiceEntity service = serviceRepository
                .findByIdAndOwner_IdAndActiveTrue(
                        serviceId, website.getOwner().getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"
                ));

        return toResponse(service);
    }
}
