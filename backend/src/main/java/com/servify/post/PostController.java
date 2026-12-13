package com.servify.post;

import com.servify.post.dto.CreatePostRequest;
import com.servify.post.dto.PostResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /** US05 — multipart com os campos de texto e as imagens na ordem (a primeira é a capa). */
    @PostMapping(path = "/api/posts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @ModelAttribute CreatePostRequest request,
            @RequestParam(name = "images", required = false) List<MultipartFile> images) {
        PostResponse post = postService.create(UUID.fromString(jwt.getSubject()), request, images);
        return ResponseEntity.created(URI.create("/api/posts/" + post.id())).body(post);
    }

    @GetMapping("/api/posts/{id}")
    public PostResponse get(@PathVariable UUID id) {
        return postService.get(id);
    }

    @GetMapping("/api/me/posts")
    public List<PostResponse> myPosts(@AuthenticationPrincipal Jwt jwt) {
        return postService.listByProvider(UUID.fromString(jwt.getSubject()));
    }
}
