package com.servify.account;

import com.servify.auth.token.TokenService;
import com.servify.like.PostLikeService;
import com.servify.post.PostService;
import com.servify.provider.ProviderProfileRepository;
import com.servify.shared.exception.InvalidFieldException;
import com.servify.storage.ImageStorage;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * US14 — Excluir conta (RF07, RN22, RNF16). Nome, e-mail e senha são sobrescritos; o perfil
 * profissional perde os dados de contato e as publicações saem das listagens. As avaliações
 * feitas pelo cliente ficam, assinadas como "Usuário removido".
 */
@Service
public class AccountDeletionService {

    private static final Logger log = LoggerFactory.getLogger(AccountDeletionService.class);

    private final UserRepository userRepository;
    private final ProviderProfileRepository profileRepository;
    private final PostService postService;
    private final PostLikeService likeService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final ImageStorage imageStorage;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public AccountDeletionService(
            UserRepository userRepository,
            ProviderProfileRepository profileRepository,
            PostService postService,
            PostLikeService likeService,
            TokenService tokenService,
            PasswordEncoder passwordEncoder,
            ImageStorage imageStorage,
            PlatformTransactionManager transactionManager,
            Clock clock) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.postService = postService;
        this.likeService = likeService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.imageStorage = imageStorage;
        this.transaction = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    public void delete(UUID userId, String password) {
        List<String> images = transaction.execute(status -> {
            User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                    .orElseThrow(AccountNotFoundException::new);
            if (!passwordEncoder.matches(password, user.getPasswordHash())) {
                throw new InvalidFieldException("password", "Senha incorreta.");
            }

            List<String> toDelete = new ArrayList<>(postService.deleteAllByProvider(userId));
            profileRepository.findById(userId).ifPresent(profile -> {
                if (profile.getAvatarPublicId() != null) {
                    toDelete.add(profile.getAvatarPublicId());
                }
                profile.anonymize("removido-" + userId);
            });

            likeService.deleteAllByUser(userId);

            // Senha aleatória com hash: ninguém consegue entrar mais nesta conta.
            user.anonymize(
                    "removido-" + userId + "@servify.invalid",
                    passwordEncoder.encode(UUID.randomUUID().toString()),
                    clock.instant());
            tokenService.revokeAll(userId);
            return toDelete;
        });

        images.forEach(this::deleteQuietly);
    }

    private void deleteQuietly(String publicId) {
        try {
            imageStorage.delete(publicId);
        } catch (RuntimeException e) {
            log.warn("Não foi possível remover a imagem {} do armazenamento.", publicId, e);
        }
    }
}
