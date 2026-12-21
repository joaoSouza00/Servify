package com.servify.search;

import com.servify.search.dto.ProviderSearchResult;
import com.servify.shared.web.PageRequests;
import com.servify.shared.web.PageResponse;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchService {

    /** RNF08 */
    static final int MAX_PAGE_SIZE = 50;

    private final SearchRepository searchRepository;

    public SearchService(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    /** US12 — sem resultado devolve página vazia, não erro. */
    @Transactional(readOnly = true)
    public PageResponse<ProviderSearchResult> search(
            String q, Short categoryId, String location, BigDecimal minRating, int page, int size) {
        SearchFilters filters = SearchFilters.of(q, categoryId, location, minRating);
        return PageResponse.from(searchRepository
                .search(filters.q(), filters.qPattern(), filters.categoryId(), filters.locationPattern(),
                        filters.minRating(), PageRequests.of(page, size, MAX_PAGE_SIZE))
                .map(SearchService::toResult));
    }

    private static ProviderSearchResult toResult(SearchRow row) {
        return new ProviderSearchResult(
                row.getSlug(),
                row.getProfessionalName(),
                row.getAvatarUrl(),
                row.getCategoryName(),
                row.getCity(),
                row.getNeighborhood(),
                row.getRatingAvg(),
                row.getRatingCount(),
                row.getCoverUrl());
    }
}
