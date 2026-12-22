package com.servify.provider;

import com.servify.provider.dto.ProviderProfileRequest;
import com.servify.provider.dto.ProviderProfileResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** US03 — Perfil profissional. Só prestadores (regra no SecurityConfig). */
@Tag(name = "Perfil profissional")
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

    @PutMapping(path = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProviderProfileResponse changeAvatar(
            @AuthenticationPrincipal Jwt jwt, @RequestParam(name = "avatar", required = false) MultipartFile avatar) {
        return service.changeAvatar(UUID.fromString(jwt.getSubject()), avatar);
    }
}
