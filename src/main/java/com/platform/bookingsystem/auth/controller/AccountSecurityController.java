
package com.platform.bookingsystem.auth.controller;



import com.platform.bookingsystem.auth.dto.*;
import com.platform.bookingsystem.auth.service.EmailVerificationService;
import com.platform.bookingsystem.auth.service.PasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AccountSecurityController {

    private final EmailVerificationService emailVerificationService;
    private final PasswordService passwordService;

    // 1. Verify email
    @GetMapping("/verify-email")
    public ResponseEntity<ApiMessageResponse> verifyEmail(
            @RequestParam String token) {

        emailVerificationService.verifyEmail(token);

        return ResponseEntity.ok(
                new ApiMessageResponse("Email verified successfully")
        );
    }

    // 2. Resend verification email
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiMessageResponse> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {

        emailVerificationService.resendVerificationEmail(
                request.getEmail()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If the account requires verification, an email will be sent"
                )
        );
    }

    // 3. Forgot password
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiMessageResponse> forgotPassword(
            @Valid @RequestBody ForgetPasswordRequest request) {

        passwordService.forgotPassword(request.getEmail());

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If an account exists, password reset instructions will be sent"
                )
        );
    }

    // 4. Reset password
    @PostMapping("/reset-password")
    public ResponseEntity<ApiMessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("Password reset successfully")
        );
    }

    // 5. Change password
    @PostMapping("/change-password")
    public ResponseEntity<ApiMessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        passwordService.changePassword(
                authentication.getName(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("Password changed successfully")
        );
    }
}
