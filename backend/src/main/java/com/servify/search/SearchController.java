package com.servify.search;

import com.servify.search.dto.ProviderSearchResult;
import com.servify.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** US12 — RF19. Pública; todos os filtros são opcionais e combináveis. */
@Tag(name = "Busca")
@RestController
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/api/providers")
    public PageResponse<ProviderSearchResult> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Short categoryId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return searchService.search(q, categoryId, location, minRating, page, size);
    }
}
