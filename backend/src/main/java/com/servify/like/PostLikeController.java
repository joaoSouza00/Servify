package com.servify.like;

import com.servify.like.dto.LikeStatus;
import com.servify.shared.web.Viewer;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** US18 — Curtir publicações (RF24). PUT e DELETE podem ser repetidos sem efeito extra. */
@Tag(name = "Curtidas")
@RestController
@RequestMapping("/api/posts/{postId}/like")
public class PostLikeController {

    private final PostLikeService likeService;

    public PostLikeController(PostLikeService likeService) {
        this.likeService = likeService;
    }

    @GetMapping
    public LikeStatus status(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID postId) {
        return likeService.status(Viewer.idOf(jwt), postId);
    }

    @PutMapping
    public LikeStatus like(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID postId) {
        return likeService.like(Viewer.idOf(jwt), postId);
    }

    @DeleteMapping
    public LikeStatus unlike(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID postId) {
        return likeService.unlike(Viewer.idOf(jwt), postId);
    }
}
