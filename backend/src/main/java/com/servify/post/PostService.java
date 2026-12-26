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
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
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
    private final Clock clock;

    public PostService(
            PostRepository postRepository,
            ProviderProfileRepository profileRepository,
            CategoryRepository categoryRepository,
            ImageStorage imageStorage,
            PlatformTransactionManager transactionManager,
            Clock clock) {
        this.postRepository = postRepository;
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.imageStorage = imageStorage;
        this.transaction = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    /**
     * US05. Tudo é validado antes do envio das imagens; o envio acontece fora da
     * transação do banco e, se a gravação falhar, as imagens enviadas são removidas.
     */
    public PostResponse create(UUID userId, CreatePostRequest request, List<MultipartFile> files) {
        ProviderProfile profile = profileRepository.findById(userId)
                .orElseThrow(() -> new ProviderProfileRequiredException(
                        "Salve o perfil profissional antes de publicar."));
        Category category = findCategory(request.categoryId());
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

    /**
     * US06. Mesmo cuidado da criação: as fotos novas sobem antes da transação e são
     * apagadas se a gravação falhar. As fotos removidas só saem do armazenamento depois do commit.
     */
    public PostResponse update(UUID userId, UUID postId, CreatePostRequest request,
            List<String> imageOrder, List<MultipartFile> files) {
        Post current = findOwnedPost(userId, postId);
        Category category = findCategory(request.categoryId());
        validatePriceRange(request);
        List<MultipartFile> newFiles = present(files);
        ImageOrder order = ImageOrder.parse(imageOrder, imageIds(current), newFiles.size());
        List<ValidImage> images = newFiles.stream().map(file -> ImageValidator.validate(file, "images")).toList();

        List<StoredImage> uploaded = upload(images);
        PostUpdate result;
        try {
            result = transaction.execute(status -> {
                Post post = findOwnedPost(userId, postId);
                Map<UUID, PostImage> existing = post.getImages().stream()
                        .collect(Collectors.toMap(PostImage::getId, Function.identity()));
                List<StoredImage> ordered = order.slots().stream()
                        .map(slot -> slot.isNew() ? uploaded.get(slot.newIndex()) : kept(existing, slot.existingId()))
                        .toList();
                Set<UUID> keptIds = order.slots().stream()
                        .filter(slot -> !slot.isNew())
                        .map(ImageOrder.Slot::existingId)
                        .collect(Collectors.toSet());
                List<String> removed = existing.values().stream()
                        .filter(image -> !keptIds.contains(image.getId()))
                        .map(PostImage::getPublicId)
                        .toList();

                post.update(category, request.description(), request.priceMin(), request.priceMax());
                // Apaga as linhas antigas antes de inserir as novas por causa do UNIQUE (post_id, position).
                post.clearImages();
                postRepository.flush();
                post.addImages(ordered);
                return new PostUpdate(PostResponse.from(postRepository.saveAndFlush(post)), removed);
            });
        } catch (RuntimeException e) {
            uploaded.forEach(image -> deleteQuietly(image.publicId()));
            throw e;
        }

        result.removedPublicIds().forEach(this::deleteQuietly);
        return result.response();
    }

    /** RN12: a publicação só some das listagens; linha e imagens ficam guardadas. */
    @Transactional
    public void delete(UUID userId, UUID postId) {
        findOwnedPost(userId, postId).markDeleted(clock.instant());
    }

    @Transactional(readOnly = true)
    public PostResponse get(UUID postId) {
        return postRepository.findVisibleById(postId)
                .map(PostResponse::from)
                .orElseThrow(PostNotFoundException::new);
    }

    /** Lança 404 quando a publicação ou a conta do prestador foi excluída. */
    @Transactional(readOnly = true)
    public void requireVisible(UUID postId) {
        if (postRepository.findVisibleById(postId).isEmpty()) {
            throw new PostNotFoundException();
        }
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

    private Post findOwnedPost(UUID userId, UUID postId) {
        Post post = postRepository.findVisibleById(postId).orElseThrow(PostNotFoundException::new);
        if (!post.isOwnedBy(userId)) {
            throw new NotPostOwnerException();
        }
        return post;
    }

    private Category findCategory(Short categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new InvalidFieldException("categoryId", "Categoria inválida."));
    }

    private static Set<UUID> imageIds(Post post) {
        return post.getImages().stream().map(PostImage::getId).collect(Collectors.toSet());
    }

    private static StoredImage kept(Map<UUID, PostImage> existing, UUID id) {
        PostImage image = existing.get(id);
        if (image == null) {
            // A foto foi removida por outra edição entre a validação e a gravação.
            throw new InvalidFieldException("images", "Imagem inválida. Recarregue a página e tente de novo.");
        }
        return image.toStoredImage();
    }

    private record PostUpdate(PostResponse response, List<String> removedPublicIds) {
    }

    /**
     * Exclusão da conta (RN22): as publicações saem de todas as listagens. Devolve os
     * identificadores das imagens para o chamador apagar do armazenamento depois do commit.
     */
    @Transactional
    public List<String> deleteAllByProvider(UUID providerId) {
        List<String> publicIds = new ArrayList<>();
        for (Post post : postRepository.findByProviderUserIdAndDeletedAtIsNull(providerId)) {
            post.markDeleted(clock.instant());
            post.getImages().forEach(image -> publicIds.add(image.getPublicId()));
        }
        return publicIds;
    }

    /** RN10 */
    private static void validatePriceRange(CreatePostRequest request) {
        if (request.priceMin() != null && request.priceMax() != null
                && request.priceMin().compareTo(request.priceMax()) > 0) {
            throw new InvalidFieldException("priceMax", "O preço máximo deve ser maior ou igual ao mínimo.");
        }
    }

    /** RN08 */
    private static List<MultipartFile> present(List<MultipartFile> files) {
        return files == null ? List.of() : files.stream().filter(file -> !file.isEmpty()).toList();
    }

    private static List<ValidImage> validateImages(List<MultipartFile> files) {
        List<MultipartFile> present = present(files);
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
