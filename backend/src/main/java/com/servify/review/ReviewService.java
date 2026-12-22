package com.servify.review;

import com.servify.account.AccountNotFoundException;
import com.servify.provider.ProviderNotFoundException;
import com.servify.provider.ProviderProfile;
import com.servify.provider.ProviderProfileRepository;
import com.servify.review.dto.MyReviewResponse;
import com.servify.review.dto.RatingSummary;
import com.servify.review.dto.RatingSummary.StarCount;
import com.servify.review.dto.ReviewRequest;
import com.servify.review.dto.ReviewResponse;
import com.servify.shared.web.PageRequests;
import com.servify.shared.web.PageResponse;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    static final int MAX_PAGE_SIZE = 30;

    private final ReviewRepository reviewRepository;
    private final ProviderProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            ProviderProfileRepository profileRepository,
            UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    /** US09. Só clientes chegam aqui (RN13, regra no SecurityConfig). */
    @Transactional
    public ReviewResponse create(UUID clientId, String slug, ReviewRequest request) {
        User client = userRepository.findByIdAndDeletedAtIsNull(clientId)
                .orElseThrow(AccountNotFoundException::new);
        ProviderProfile provider = lockProvider(slug);
        if (reviewRepository.existsByClientIdAndProviderUserId(clientId, provider.getUserId())) {
            throw new AlreadyReviewedException();
        }

        Review review;
        try {
            review = reviewRepository.saveAndFlush(
                    new Review(provider, client, request.rating().shortValue(), request.comment()));
        } catch (DataIntegrityViolationException e) {
            // Dois envios ao mesmo tempo: o UNIQUE do banco segura o segundo.
            throw new AlreadyReviewedException();
        }
        reviewRepository.recalculateRating(provider.getUserId());
        return toResponse(review, client);
    }

    /** Minha conta: as avaliações que o cliente fez, das mais recentes para as mais antigas. */
    @Transactional(readOnly = true)
    public PageResponse<MyReviewResponse> listMine(UUID clientId, int page, int size) {
        return PageResponse.from(reviewRepository
                .findByClient(clientId, PageRequests.of(page, size, MAX_PAGE_SIZE))
                .map(review -> new MyReviewResponse(
                        review.getId(),
                        review.getRating(),
                        review.getComment(),
                        review.getCreatedAt(),
                        review.getUpdatedAt(),
                        new MyReviewResponse.Provider(
                                review.getProvider().getSlug(),
                                review.getProvider().getProfessionalName(),
                                review.getProvider().getAvatarUrl()))));
    }

    /** US10 — a avaliação que o cliente logado deixou para este prestador, se houver. */
    @Transactional(readOnly = true)
    public ReviewResponse mine(UUID clientId, String slug) {
        ProviderProfile provider = findProvider(slug);
        return reviewRepository.findByClientIdAndProviderUserId(clientId, provider.getUserId())
                .map(review -> toResponse(review, review.getClient()))
                .orElseThrow(ReviewNotFoundException::new);
    }

    /** US10 — RN18 e RN16. */
    @Transactional
    public ReviewResponse update(UUID clientId, UUID reviewId, ReviewRequest request) {
        Review review = findOwnReview(clientId, reviewId);
        UUID providerId = review.getProvider().getUserId();
        profileRepository.findByIdForUpdate(providerId);
        review.update(request.rating().shortValue(), request.comment());
        reviewRepository.flush();
        ReviewResponse response = toResponse(review, review.getClient());
        reviewRepository.recalculateRating(providerId);
        return response;
    }

    /** US10 — a exclusão é definitiva; a nota do prestador volta a ser calculada sem ela. */
    @Transactional
    public void delete(UUID clientId, UUID reviewId) {
        Review review = findOwnReview(clientId, reviewId);
        UUID providerId = review.getProvider().getUserId();
        profileRepository.findByIdForUpdate(providerId);
        reviewRepository.delete(review);
        reviewRepository.recalculateRating(providerId);
    }

    /** US11 — RF17: das mais recentes para as mais antigas. */
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> list(String slug, int page, int size) {
        ProviderProfile provider = findProvider(slug);
        return PageResponse.from(reviewRepository
                .findByProviderUserIdOrderByCreatedAtDescIdDesc(
                        provider.getUserId(), PageRequests.of(page, size, MAX_PAGE_SIZE))
                .map(review -> toResponse(review, review.getClient())));
    }

    /** US11 — RF18. A distribuição sempre traz as cinco notas, mesmo as que estão zeradas. */
    @Transactional(readOnly = true)
    public RatingSummary summary(String slug) {
        ProviderProfile provider = findProvider(slug);
        Map<Integer, Long> counts = new HashMap<>();
        for (Object[] row : reviewRepository.countByRating(provider.getUserId())) {
            counts.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
        }
        List<StarCount> distribution = IntStream.iterate(5, stars -> stars >= 1, stars -> stars - 1)
                .mapToObj(stars -> new StarCount(stars, counts.getOrDefault(stars, 0L)))
                .toList();
        return new RatingSummary(provider.getRatingAvg(), provider.getRatingCount(), distribution);
    }

    private Review findOwnReview(UUID clientId, UUID reviewId) {
        Review review = reviewRepository.findWithClientById(reviewId).orElseThrow(ReviewNotFoundException::new);
        if (!review.isWrittenBy(clientId)) {
            throw new NotReviewAuthorException();
        }
        return review;
    }

    private ProviderProfile findProvider(String slug) {
        return profileRepository.findPublicBySlug(slug).orElseThrow(ProviderNotFoundException::new);
    }

    /**
     * Trava a linha do prestador até o fim da transação. Sem isso, duas avaliações
     * simultâneas podiam recalcular a média sem enxergar uma à outra.
     */
    private ProviderProfile lockProvider(String slug) {
        ProviderProfile provider = findProvider(slug);
        return profileRepository.findByIdForUpdate(provider.getUserId())
                .orElseThrow(ProviderNotFoundException::new);
    }

    private static ReviewResponse toResponse(Review review, User author) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                AuthorName.of(author.getName(), author.getDeletedAt() != null),
                review.getCreatedAt(),
                review.getUpdatedAt());
    }
}
