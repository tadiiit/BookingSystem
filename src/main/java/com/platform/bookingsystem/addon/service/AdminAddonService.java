package com.platform.bookingsystem.addon.service;

import com.platform.bookingsystem.addon.dto.AddonResponse;
import com.platform.bookingsystem.addon.dto.CreateAddonRequest;
import com.platform.bookingsystem.addon.entity.Addon;
import com.platform.bookingsystem.addon.repository.AddonRepository;
import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAddonService {

    private final AddonRepository addonRepository;
    private final UserRepository userRepository;

    private User getVerifiedOwner(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw new AccessDeniedException(
                    "Account verification required");
        }

        return user;
    }

    @Transactional
    public AddonResponse create(
            String email, CreateAddonRequest request) {

        User owner = getVerifiedOwner(email);

        Addon addon = new Addon();

        addon.setName(request.name());
        addon.setDescription(request.description());
        addon.setPrice(request.price());
        addon.setActive(true);
        addon.setOwner(owner);

        return toResponse(addonRepository.save(addon));
    }

    @Transactional(readOnly = true)
    public List<AddonResponse> getMyAddons(String email) {

        User owner = getVerifiedOwner(email);

        return addonRepository
                .findAllByOwner_Id(owner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AddonResponse update(
            Long id,
            String email,
            CreateAddonRequest request) {

        User owner = getVerifiedOwner(email);

        Addon addon = addonRepository
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Add-on not found or access denied"));

        addon.setName(request.name());
        addon.setDescription(request.description());
        addon.setPrice(request.price());

        return toResponse(addonRepository.save(addon));
    }

    @Transactional
    public void delete(Long id, String email) {

        User owner = getVerifiedOwner(email);

        Addon addon = addonRepository
                .findByIdAndOwner_Id(id, owner.getId())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Add-on not found or access denied"));

        addonRepository.delete(addon);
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
}
