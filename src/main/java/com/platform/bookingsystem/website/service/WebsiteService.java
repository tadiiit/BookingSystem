package com.platform.bookingsystem.website.service;

import com.platform.bookingsystem.auth.entity.Role;
import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.repository.UserRepository;
import com.platform.bookingsystem.website.dto.CreateWebsiteRequest;
import com.platform.bookingsystem.website.dto.WebsiteResponse;
import com.platform.bookingsystem.website.entity.Website;
import com.platform.bookingsystem.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebsiteService {

    private final WebsiteRepository websiteRepository;
    private final UserRepository userRepository;

    @Transactional
    public WebsiteResponse createWebsite(CreateWebsiteRequest request) {

        String domain = request.domain()
                .trim()
                .toLowerCase();

        if (websiteRepository.existsByDomain(domain)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Website domain already exists"
            );
        }

        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner not found"
                ));

        if (owner.getRole() == Role.STORE_ADMIN
                && ! owner.getId().equals(owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only add a website for your own account"
            );
        }

        if (!owner.isEnabled() || !owner.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner account must be enabled and email verified"
            );
        }

        Website website = new Website();

        website.setDomain(domain);
        website.setApiKey("bk_" + UUID.randomUUID().toString().replace("-", ""));
        website.setActive(true);
        website.setOwner(owner);

        Website savedWebsite = websiteRepository.save(website);

        return new WebsiteResponse(
                savedWebsite.getId(),
                savedWebsite.getDomain(),
                savedWebsite.getApiKey(),
                savedWebsite.isActive(),
                owner.getId(),
                owner.getName(),
                owner.getEmail()
        );
    }
}
