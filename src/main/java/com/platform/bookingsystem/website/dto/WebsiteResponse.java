package com.platform.bookingsystem.website.dto;

public record WebsiteResponse(

        Long id,
        String domain,
        String apiKey,
        boolean active,
        Long ownerId,
        String ownerName,
        String ownerEmail

) {}
