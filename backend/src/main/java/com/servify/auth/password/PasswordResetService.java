package com.servify.auth.password;

import com.servify.auth.LoginAttemptService;
import com.servify.auth.token.TokenHasher;
import com.servify.auth.token.TokenService;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

/** US15 — Redefinir senha (RF05). */
@Service
public class PasswordResetService {

    private static final int TOKEN_BYTES = 32;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordResetMailer mailer;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;
    private final PasswordResetProperties properties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordResetMailer mailer,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            LoginAttemptService loginAttemptService,
            PasswordResetProperties properties,
            Clock clock) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.mailer = mailer;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.loginAttemptService = loginAttemptService;
        this.properties = properties;
        this.clock = clock;
    }

    /** E-mail desconhecido não gera erro: a resposta não pode revelar quem tem conta. */
    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmailAndDeletedAtIsNull(email).ifPresent(this::sendNewLink);
    }

    @Transactional
    public void reset(String rawToken, String newPassword) {
        Instant now = clock.instant();
        PasswordResetToken token = tokenRepository.findForUpdate(TokenHasher.sha256(rawToken))
                .filter(t -> t.isUsable(now))
                .orElseThrow(InvalidResetTokenException::new);
        User user = token.getUser();

        token.markUsed(now);
        user.changePassword(passwordEncoder.encode(newPassword));
        tokenService.revokeAll(user.getId());
        loginAttemptService.reset(user.getEmail());
    }

    private void sendNewLink(User user) {
        Instant now = clock.instant();
        tokenRepository.invalidatePending(user.getId(), now);

        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokenRepository.save(new PasswordResetToken(user, TokenHasher.sha256(rawToken), now.plus(properties.ttl())));

        String link = UriComponentsBuilder.fromUriString(properties.frontendUrl())
                .path("/redefinir-senha")
                .queryParam("token", rawToken)
                .toUriString();
        mailer.sendResetLink(user.getEmail(), user.getName(), link);
    }
}
