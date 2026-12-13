package com.servify.auth;

import com.servify.auth.dto.LoginRequest;
import com.servify.auth.dto.RegisterRequest;
import com.servify.auth.token.IssuedTokens;
import com.servify.auth.token.TokenService;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttempts;

    /**
     * Hash usado quando o e-mail não existe. Comparar a senha mesmo assim faz o
     * login demorar o mesmo tempo nos dois casos, e o tempo de resposta não
     * revela quais e-mails têm conta.
     */
    private final String dummyPasswordHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            LoginAttemptService loginAttempts) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.loginAttempts = loginAttempts;
        this.dummyPasswordHash = passwordEncoder.encode("senha-ficticia-para-tempo-constante");
    }

    /** Usuário autenticado e os tokens da sessão. */
    public record AuthSession(User user, IssuedTokens tokens) {
    }

    /**
     * US01: cria a conta e já inicia a sessão.
     * O e-mail chega normalizado pelo {@link RegisterRequest}.
     */
    @Transactional
    public AuthSession register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyRegisteredException();
        }

        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                request.role());

        try {
            // flush imediato: se dois cadastros com o mesmo e-mail chegarem juntos,
            // a constraint UNIQUE do banco barra o segundo aqui.
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyRegisteredException();
        }

        return new AuthSession(user, tokenService.issueFor(user));
    }

    /**
     * US02: login com e-mail e senha (RF02), com limite de tentativas (RNF04).
     * Sem transação própria: a comparação BCrypt é lenta de propósito e não deve
     * segurar uma conexão do banco; a emissão dos tokens tem a sua transação.
     */
    public AuthSession login(LoginRequest request) {
        String email = request.email();
        loginAttempts.checkAllowed(email);

        Optional<User> user = userRepository.findByEmailAndDeletedAtIsNull(email);
        String hash = user.map(User::getPasswordHash).orElse(dummyPasswordHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        if (user.isEmpty() || !passwordMatches) {
            loginAttempts.registerFailure(email);
            throw new InvalidCredentialsException();
        }

        loginAttempts.reset(email);
        return new AuthSession(user.get(), tokenService.issueFor(user.get()));
    }

    /** US02: troca o refresh token por um par novo (RF03). */
    public AuthSession refresh(String refreshToken) {
        TokenService.Refreshed refreshed = tokenService.refresh(refreshToken);
        return new AuthSession(refreshed.user(), refreshed.tokens());
    }

    /** US02: encerra a sessão (RF04). */
    public void logout(String refreshToken) {
        tokenService.revoke(refreshToken);
    }
}
