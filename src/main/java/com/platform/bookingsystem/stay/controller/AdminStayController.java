package com.platform.bookingsystem.stay.controller;


import com.platform.bookingsystem.auth.service.CustomDetailsService;
import com.platform.bookingsystem.stay.dto.CreateStayRequest;
import com.platform.bookingsystem.stay.dto.StayResponse;
import com.platform.bookingsystem.stay.service.AdminStayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stays")
@PreAuthorize("hasAnyRole('STORE_ADMIN', 'ADMIN', 'STORE_EMPLOYEE')")
@RequiredArgsConstructor
public class AdminStayController {

    private final AdminStayService adminStayService;

    @PostMapping
    public StayResponse create(
            @Valid @RequestBody CreateStayRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return adminStayService.create(
                principal.getUsername(), request);
    }

    @GetMapping
    public List<StayResponse> getMyStays(
            @AuthenticationPrincipal UserDetails principal) {

        return adminStayService.getMyStays(
                principal.getUsername());
    }

    @PutMapping("/{id}")
    public StayResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CreateStayRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return adminStayService.update(
                id, principal.getUsername(), request);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {

        adminStayService.delete(
                id, principal.getUsername());
    }
}