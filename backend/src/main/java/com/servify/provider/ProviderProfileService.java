package com.servify.provider;

import com.servify.account.AccountNotFoundException;
import com.servify.category.Category;
import com.servify.category.CategoryRepository;
import com.servify.provider.dto.ProviderProfileRequest;
import com.servify.provider.dto.ProviderProfileResponse;
import com.servify.shared.exception.InvalidFieldException;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProviderProfileService {

    private final ProviderProfileRepository profileRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProviderProfileService(
            ProviderProfileRepository profileRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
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
