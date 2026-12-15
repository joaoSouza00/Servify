package com.servify.post;

import com.servify.category.Category;
import com.servify.category.CategoryRepository;
import com.servify.post.dto.CreatePostRequest;
import com.servify.post.dto.PostResponse;
import com.servify.post.dto.PostSummary;
import com.servify.provider.ProviderProfile;
import com.servify.provider.ProviderProfileRepository;
import com.servify.provider.ProviderProfileRequiredException;
import com.servify.shared.exception.InvalidFieldException;
import com.servify.storage.ImageStorage;
import com.servify.storage.ImageValidator;
import com.servify.storage.ImageValidator.ValidImage;
import com.servify.storage.StoredImage;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PostService {

    static final int MAX_IMAGES = 5;
    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    private final PostRepository postRepository;
    private final ProviderProfileRepository profileRepository;
    private final CategoryRepository categoryRepository;
    private final ImageStorage imageStorage;
    private final TransactionTemplate transaction;

    public PostService(
            PostRepository postRepository,
            ProviderProfileRepository profileRepository,
            CategoryRepository categoryRepository,
            ImageStorage imageStorage,
            PlatformTransactionManager transactionManager) {
        this.postRepository = postRepository;
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.imageStorage = imageStorage;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    /**
     * US05. Tudo é validado antes do envio das imagens; o envio acontece fora da
     * transação do banco e, se a gravação falhar, as imagens enviadas são removidas.
     */
    public PostResponse create(UUID userId, CreatePostRequest request, List<MultipartFile> files) {
        ProviderProfile profile = profileRepository.findById(userId)
                .orElseThrow(() -> new ProviderProfileRequiredException(
                        "Salve o perfil profissional antes de publicar."));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new InvalidFieldException("categoryId", "Categoria inválida."));
        validatePriceRange(request);
        List<ValidImage> images = validateImages(files);

        List<StoredImage> stored = upload(images);
        try {
            return transaction.execute(status -> {
                Post post = new Post(profile, category, request.description(), request.priceMin(), request.priceMax());
                post.addImages(stored);
                return PostResponse.from(postRepository.saveAndFlush(post));
            });
        } catch (RuntimeException e) {
            stored.forEach(image -> deleteQuietly(image.publicId()));
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public PostResponse get(UUID postId) {
        return postRepository.findByIdAndDeletedAtIsNull(postId)
                .map(PostResponse::from)
                .orElseThrow(PostNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> listByProvider(UUID providerId) {
        return postRepository.findByProviderUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(providerId).stream()
                .map(PostResponse::from)
                .toList();
    }

    /** Portfólio público (US08), das publicações mais recentes para as mais antigas. */
    @Transactional(readOnly = true)
    public Page<PostSummary> listSummariesByProvider(UUID providerId, Pageable pageable) {
        return postRepository.findSummariesByProvider(providerId, pageable);
    }

    @Transactional(readOnly = true)
    public long countByProvider(UUID providerId) {
        return postRepository.countByProviderUserIdAndDeletedAtIsNull(providerId);
    }

    /** RN10 */
    private static void validatePriceRange(CreatePostRequest request) {
        if (request.priceMin() != null && request.priceMax() != null
                && request.priceMin().compareTo(request.priceMax()) > 0) {
            throw new InvalidFieldException("priceMax", "O preço máximo deve ser maior ou igual ao mínimo.");
        }
    }

    /** RN08 */
    private static List<ValidImage> validateImages(List<MultipartFile> files) {
        List<MultipartFile> present = files == null ? List.of() : files.stream().filter(f -> !f.isEmpty()).toList();
        if (present.isEmpty()) {
            throw new InvalidFieldException("images", "Envie pelo menos uma imagem.");
        }
        if (present.size() > MAX_IMAGES) {
            throw new InvalidFieldException("images", "Envie no máximo 5 imagens.");
        }
        return present.stream().map(file -> ImageValidator.validate(file, "images")).toList();
    }

    private List<StoredImage> upload(List<ValidImage> images) {
        List<StoredImage> stored = new ArrayList<>();
        try {
            for (ValidImage image : images) {
                stored.add(imageStorage.upload(image.content(), image.type(), "posts"));
            }
            return stored;
        } catch (RuntimeException e) {
            stored.forEach(image -> deleteQuietly(image.publicId()));
            throw e;
        }
    }

    private void deleteQuietly(String publicId) {
        try {
            imageStorage.delete(publicId);
        } catch (RuntimeException e) {
            log.warn("Não foi possível remover a imagem {} do armazenamento.", publicId, e);
        }
    }
}
