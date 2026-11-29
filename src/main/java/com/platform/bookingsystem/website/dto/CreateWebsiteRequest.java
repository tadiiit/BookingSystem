package com.platform.bookingsystem.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateWebsiteRequest(

        @NotBlank
        @Size(max = 255)
        String domain,

        @NotNull
        Long ownerId

) {}
