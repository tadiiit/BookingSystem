package com.platform.bookingsystem.addon.controller;

import com.platform.bookingsystem.addon.dto.AddonResponse;
import com.platform.bookingsystem.addon.dto.CreateAddonRequest;
import com.platform.bookingsystem.addon.service.AdminAddonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/addons")
@PreAuthorize("hasAnyRole('STORE_ADMIN', 'ADMIN', 'STORE_EMPLOYEE')")
@RequiredArgsConstructor
public class AdminAddonController {

    private final AdminAddonService adminAddonService;

    @PostMapping
    public AddonResponse create(
            @Valid @RequestBody CreateAddonRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return adminAddonService.create(
                principal.getUsername(), request);
    }

    @GetMapping
    public List<AddonResponse> getMyAddons(
            @AuthenticationPrincipal UserDetails principal) {

        return adminAddonService.getMyAddons(
                principal.getUsername());
    }

    @PutMapping("/{id}")
    public AddonResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CreateAddonRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return adminAddonService.update(
                id, principal.getUsername(), request);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {

        adminAddonService.delete(id, principal.getUsername());
    }
}
