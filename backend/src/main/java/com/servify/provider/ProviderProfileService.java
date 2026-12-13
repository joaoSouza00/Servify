package com.servify.provider;

import com.servify.account.AccountNotFoundException;
import com.servify.category.Category;
import com.servify.category.CategoryRepository;
import com.servify.provider.dto.ProviderProfileRequest;
import com.servify.provider.dto.ProviderProfileResponse;
import com.servify.shared.exception.InvalidFieldException;
import com.servify.storage.ImageStorage;
import com.servify.storage.ImageValidator;
import com.servify.storage.StoredImage;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProviderProfileService {

    private static final Logger log = LoggerFactory.getLogger(ProviderProfileService.class);

    private final ProviderProfileRepository profileRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ImageStorage imageStorage;
    private final TransactionTemplate transaction;

    public ProviderProfileService(
            ProviderProfileRepository profileRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            ImageStorage imageStorage,
            PlatformTransactionManager transactionManager) {
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.imageStorage = imageStorage;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Transactional(readOnly = true)
    public ProviderProfileResponse get(UUID userId) {
        return profileRepository.findById(userId)
                .map(ProviderProfileResponse::from)
                .orElseGet(() -> ProviderProfileResponse.empty(findUser(userId).getName()));
    }

    @Transactional
    public ProviderProfileResponse save(UUID userId, ProviderProfileRequest request) {
        findUser(userId);

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new InvalidFieldException("categoryId", "Categoria inválida."));
        String whatsapp = WhatsAppNumber.normalize(request.whatsapp())
                .orElseThrow(() -> new InvalidFieldException("whatsapp",
                        "WhatsApp inválido. Informe um celular com DDD, ex.: (51) 99999-9999."));

        ProviderProfile profile = profileRepository.findById(userId)
                .orElseGet(() -> new ProviderProfile(userId));

        // O slug muda só quando o nome profissional muda, para não quebrar links já compartilhados.
        String slug = request.professionalName().equals(profile.getProfessionalName())
                ? profile.getSlug()
                : uniqueSlug(request.professionalName(), userId);

        profile.update(slug, request.professionalName(), category, request.city(),
                request.neighborhood(), whatsapp, request.bio());
        return ProviderProfileResponse.from(profileRepository.save(profile));
    }

    /**
     * Foto de perfil (RF08), que completa o perfil (RN05). O envio ao provedor acontece
     * fora da transação; se o banco falhar, a imagem enviada é removida.
     */
    public ProviderProfileResponse changeAvatar(UUID userId, MultipartFile file) {
        if (!profileRepository.existsById(userId)) {
            throw new ProviderProfileRequiredException("Salve o perfil profissional antes de enviar a foto.");
        }
        ImageValidator.ValidImage image = ImageValidator.validate(file, "avatar");
        StoredImage stored = imageStorage.upload(image.content(), image.type(), "avatars");

        AvatarChange change;
        try {
            change = transaction.execute(status -> {
                ProviderProfile profile = profileRepository.findById(userId).orElseThrow();
                String previousPublicId = profile.getAvatarPublicId();
                profile.changeAvatar(stored.url(), stored.publicId());
                return new AvatarChange(ProviderProfileResponse.from(profile), previousPublicId);
            });
        } catch (RuntimeException e) {
            deleteQuietly(stored.publicId());
            throw e;
        }

        if (change.previousPublicId() != null) {
            deleteQuietly(change.previousPublicId());
        }
        return change.response();
    }

    private record AvatarChange(ProviderProfileResponse response, String previousPublicId) {
    }

    private void deleteQuietly(String publicId) {
        try {
            imageStorage.delete(publicId);
        } catch (RuntimeException e) {
            log.warn("Não foi possível remover a imagem {} do armazenamento.", publicId, e);
        }
    }

    /** RN06: em caso de conflito, recebe sufixo numérico (carlos-reformas-2). */
    private String uniqueSlug(String professionalName, UUID userId) {
        String base = SlugGenerator.fromName(professionalName);
        String candidate = base;
        for (int suffix = 2; profileRepository.existsBySlugAndUserIdNot(candidate, userId); suffix++) {
            candidate = base + "-" + suffix;
        }
        return candidate;
    }

    private User findUser(UUID userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(AccountNotFoundException::new);
    }
}
