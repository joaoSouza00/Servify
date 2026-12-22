package com.servify.publicprofile;

import com.servify.post.dto.PostSummary;
import com.servify.publicprofile.dto.PublicProfileResponse;
import com.servify.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** US08 — Perfil público, sem login (RF09, RF10). */
@Tag(name = "Perfis públicos")
@RestController
@RequestMapping("/api/providers/{slug}")
public class PublicProfileController {

    private final PublicProfileService service;

    public PublicProfileController(PublicProfileService service) {
        this.service = service;
    }

    @GetMapping
    public PublicProfileResponse get(@PathVariable String slug) {
        return service.get(slug);
    }

    @GetMapping("/posts")
    public PageResponse<PostSummary> posts(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return service.listPosts(slug, page, size);
    }
}
