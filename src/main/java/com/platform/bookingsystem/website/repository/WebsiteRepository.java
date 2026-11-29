package com.platform.bookingsystem.website.repository;


import com.platform.bookingsystem.website.entity.Website;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebsiteRepository
        extends JpaRepository<Website, Long> {

    Optional<Website> findByApiKeyAndActiveTrue(String apiKey);

    Optional<Website> findByIdAndOwner_IdAndActiveTrue(
            Long websiteId,
            Long ownerId
    );

    boolean existsByDomain(String domain);
}
