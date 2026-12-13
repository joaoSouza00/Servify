package com.servify.account;

import com.servify.account.dto.ChangePasswordRequest;
import com.servify.account.dto.UpdateAccountRequest;
import com.servify.auth.AuthService.AuthSession;
import com.servify.auth.EmailAlreadyRegisteredException;
import com.servify.auth.token.TokenService;
import com.servify.shared.exception.InvalidFieldException;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** US04 — Minha conta (RF06). */
@Service
public class AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AccountService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public User get(UUID userId) {
        return findUser(userId);
    }

    @Transactional
    public User update(UUID userId, UpdateAccountRequest request) {
        User user = findUser(userId);
        if (userRepository.existsByEmailAndIdNot(request.email(), userId)) {
            throw new EmailAlreadyRegisteredException();
        }
        user.updateDetails(request.name(), request.email());
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyRegisteredException();
        }
    }

    /**
     * Troca a senha e encerra todas as sessões (quem tinha a senha antiga perde o acesso).
     * A sessão atual continua com um par de tokens novo.
     */
    @Transactional
    public AuthSession changePassword(UUID userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidFieldException("currentPassword", "Senha atual incorreta.");
        }
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        tokenService.revokeAll(userId);
        return new AuthSession(user, tokenService.issueFor(user));
    }

    private User findUser(UUID userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(AccountNotFoundException::new);
    }
}
