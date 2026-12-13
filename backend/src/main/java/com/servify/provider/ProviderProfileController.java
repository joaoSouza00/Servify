package com.servify.provider;

import com.servify.provider.dto.ProviderProfileRequest;
import com.servify.provider.dto.ProviderProfileResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** US03 — Perfil profissional. Só prestadores (regra no SecurityConfig). */
@RestController
@RequestMapping("/api/me/provider-profile")
public class ProviderProfileController {

    private final ProviderProfileService service;

    public ProviderProfileController(ProviderProfileService service) {
        this.service = service;
    }

    @GetMapping
    public ProviderProfileResponse get(@AuthenticationPrincipal Jwt jwt) {
        return service.get(UUID.fromString(jwt.getSubject()));
    }

    @PutMapping
    public ProviderProfileResponse save(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProviderProfileRequest request) {
        return service.save(UUID.fromString(jwt.getSubject()), request);
    }
}
