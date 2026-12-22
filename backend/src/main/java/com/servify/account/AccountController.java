package com.servify.account;

import static com.servify.auth.SessionResponses.withSession;

import com.servify.account.dto.ChangePasswordRequest;
import com.servify.account.dto.DeleteAccountRequest;
import com.servify.account.dto.UpdateAccountRequest;
import com.servify.auth.SessionResponses;
import com.servify.auth.dto.AuthResponse;
import com.servify.auth.dto.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Minha conta")
@RestController
@RequestMapping("/api/me")
public class AccountController {

    private final AccountService accountService;
    private final AccountDeletionService deletionService;

    public AccountController(AccountService accountService, AccountDeletionService deletionService) {
        this.accountService = accountService;
        this.deletionService = deletionService;
    }

    @GetMapping
    public UserResponse get(@AuthenticationPrincipal Jwt jwt) {
        return UserResponse.from(accountService.get(userId(jwt)));
    }

    @PatchMapping
    public UserResponse update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateAccountRequest request) {
        return UserResponse.from(accountService.update(userId(jwt), request));
    }

    /** Responde com uma sessão nova, porque a troca de senha encerra as anteriores. */
    @PutMapping("/password")
    public ResponseEntity<AuthResponse> changePassword(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordRequest request) {
        return withSession(ResponseEntity.ok(), accountService.changePassword(userId(jwt), request));
    }

    /** US14. Pede a senha de novo e encerra a sessão apagando o cookie. */
    @DeleteMapping
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody DeleteAccountRequest request) {
        deletionService.delete(userId(jwt), request.password());
        return SessionResponses.ended();
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
