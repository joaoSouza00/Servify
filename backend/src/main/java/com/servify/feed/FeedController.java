package com.servify.feed;

import com.servify.feed.dto.FeedItem;
import com.servify.shared.web.PageResponse;
import com.servify.shared.web.Viewer;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** US07 — Feed público (RF13), das publicações mais recentes para as mais antigas. */
@Tag(name = "Feed")
@RestController
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping("/api/feed")
    public PageResponse<FeedItem> feed(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Short categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return feedService.list(categoryId, city, Viewer.idOf(jwt), page, size);
    }

    /** US17 — opções do seletor de cidade. */
    @GetMapping("/api/feed/cities")
    public List<String> cities() {
        return feedService.cities();
    }
}
