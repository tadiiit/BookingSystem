package com.platform.bookingsystem.service.controller;

import com.platform.bookingsystem.service.dto.CreateServiceRequest;
import com.platform.bookingsystem.service.dto.ServiceResponse;
import com.platform.bookingsystem.service.service.AdminServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/services")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('STORE_ADMIN', 'ADMIN', 'STORE_EMPLOYEE')")
public class AdminServiceController {

    private final AdminServiceService adminService;

    @PostMapping
    public ServiceResponse create(
            @Valid @RequestBody CreateServiceRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return adminService.create(
                principal.getUsername(), request);
    }

    @GetMapping
    public List<ServiceResponse> getMyServices(
            @AuthenticationPrincipal UserDetails principal) {

        return adminService.getMyServices(
                principal.getUsername());
    }

    @PutMapping("/{id}")
    public ServiceResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CreateServiceRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return adminService.update(
                id, principal.getUsername(), request);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {

        adminService.delete(id, principal.getUsername());
    }
}
