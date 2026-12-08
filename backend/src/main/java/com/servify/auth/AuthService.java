package com.servify.auth;

import com.servify.auth.dto.RegisterRequest;
import com.servify.auth.token.IssuedTokens;
import com.servify.auth.token.TokenService;
import com.servify.user.User;
import com.servify.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /** Resultado do cadastro: o usuário criado e os tokens da primeira sessão. */
    public record Registration(User user, IssuedTokens tokens) {
    }

    /**
     * US01: cria a conta e já inicia a sessão.
     * O e-mail chega normalizado pelo {@link RegisterRequest}.
     */
    @Transactional
    public Registration register(RegisterRequest request) {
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

        return new Registration(user, tokenService.issueFor(user));
    }
}
