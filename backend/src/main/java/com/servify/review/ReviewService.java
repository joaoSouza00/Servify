package com.servify.review;

import com.servify.account.AccountNotFoundException;
import com.servify.provider.ProviderNotFoundException;
import com.servify.provider.ProviderProfile;
import com.servify.provider.ProviderProfileRepository;
import com.servify.review.dto.ReviewRequest;
import com.servify.review.dto.ReviewResponse;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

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

    /**
     * Trava a linha do prestador até o fim da transação. Sem isso, duas avaliações
     * simultâneas podiam recalcular a média sem enxergar uma à outra.
     */
    private ProviderProfile lockProvider(String slug) {
        ProviderProfile provider = profileRepository.findPublicBySlug(slug)
                .orElseThrow(ProviderNotFoundException::new);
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
