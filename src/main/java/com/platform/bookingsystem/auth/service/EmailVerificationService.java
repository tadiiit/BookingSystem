package com.platform.bookingsystem.auth.service;


import com.platform.bookingsystem.auth.entity.User;
import com.platform.bookingsystem.auth.entity.VerificationToken;
import com.platform.bookingsystem.auth.repository.UserRepository;
import com.platform.bookingsystem.auth.repository.VerificationTokenRepository;
import com.platform.bookingsystem.auth.security.TokenUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;

    private static final long TOKEN_EXPIRY_HOURS = 24;

    @Transactional
    public void createVerificationToken(User user) {

        if (user.isEmailVerified()) {
            return;
        }

        tokenRepository.deleteByUser(user);

        String rawToken = TokenUtils.generateToken();

        VerificationToken verificationToken = new VerificationToken();

        verificationToken.setUser(user);
        verificationToken.setTokenHash(
                TokenUtils.hashToken(rawToken)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS)
        );

        tokenRepository.save(verificationToken);

        emailService.sendVerificationEmail(
                user.getEmail(),
                rawToken
        );
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Invalid verification token");
        }

        String tokenHash = TokenUtils.hashToken(rawToken);

        VerificationToken verificationToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification token"
                                )
                        );

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification token has already been used"
            );
        }

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Verification token has expired"
            );
        }

        com.platform.bookingsystem.auth.entity.User user = verificationToken.getUser();

        user.setEmailVerified(true);
        user.setEnabled(true);

        verificationToken.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        tokenRepository.save(verificationToken);
    }

    @Transactional
    public void resendVerificationEmail(String email) {

        userRepository.findByEmail(email)
                .filter(user ->
                        !user.isEmailVerified() && !user.isEnabled()
                )
                .ifPresent(this::createVerificationToken);
    }
}
