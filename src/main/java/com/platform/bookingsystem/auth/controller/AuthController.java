
package com.platform.bookingsystem.auth.controller;

import com.platform.bookingsystem.auth.dto.AuthResponse;
import com.platform.bookingsystem.auth.dto.LoginRequest;
import com.platform.bookingsystem.auth.dto.RegisterRequest;
import com.platform.bookingsystem.auth.dto.UserResponse;
import com.platform.bookingsystem.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/store-admin")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // Optional customer registration
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    // Authenticated user profile
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                authService.getCurrentUserByEmail(userDetails.getUsername())
        );
    }
}
