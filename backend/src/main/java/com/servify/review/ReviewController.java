package com.servify.review;

import com.servify.review.dto.MyReviewResponse;
import com.servify.review.dto.RatingSummary;
import com.servify.review.dto.ReviewRequest;
import com.servify.review.dto.ReviewResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import com.servify.shared.web.PageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Avaliações")
@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** US09 — RF15 */
    @PostMapping("/api/providers/{slug}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String slug, @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(UUID.fromString(jwt.getSubject()), slug, request);
    }

    /** US11 — lista pública e paginada (RF17). */
    @GetMapping("/api/providers/{slug}/reviews")
    public PageResponse<ReviewResponse> list(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return reviewService.list(slug, page, size);
    }

    /** US11 — distribuição por estrelas (RF18). */
    @GetMapping("/api/providers/{slug}/reviews/summary")
    public RatingSummary summary(@PathVariable String slug) {
        return reviewService.summary(slug);
    }

    @GetMapping("/api/providers/{slug}/reviews/mine")
    public ReviewResponse mine(@AuthenticationPrincipal Jwt jwt, @PathVariable String slug) {
        return reviewService.mine(UUID.fromString(jwt.getSubject()), slug);
    }

    /** US10 — RF16 */
    @PutMapping("/api/reviews/{id}")
    public ReviewResponse update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody ReviewRequest request) {
        return reviewService.update(UUID.fromString(jwt.getSubject()), id, request);
    }

    @DeleteMapping("/api/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        reviewService.delete(UUID.fromString(jwt.getSubject()), id);
    }

    @GetMapping("/api/me/reviews")
    public PageResponse<MyReviewResponse> listMine(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return reviewService.listMine(UUID.fromString(jwt.getSubject()), page, size);
    }
}
