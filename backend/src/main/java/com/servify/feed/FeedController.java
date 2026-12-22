package com.servify.feed;

import com.servify.feed.dto.FeedItem;
import com.servify.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
            @RequestParam(required = false) Short categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return feedService.list(categoryId, page, size);
    }
}
