package com.servify.feed;

import com.servify.feed.dto.FeedItem;
import com.servify.shared.web.PageRequests;
import com.servify.shared.web.PageResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedService {

    /** RNF08 */
    static final int MAX_PAGE_SIZE = 50;

    private final FeedRepository feedRepository;

    public FeedService(FeedRepository feedRepository) {
        this.feedRepository = feedRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<FeedItem> list(Short categoryId, String city, UUID viewerId, int page, int size) {
        return PageResponse.from(feedRepository
                .findFeed(categoryId, city == null ? "" : city.strip(), viewerId,
                        PageRequests.of(page, size, MAX_PAGE_SIZE))
                .map(FeedRow::toItem));
    }

    @Transactional(readOnly = true)
    public List<String> cities() {
        return feedRepository.findCities();
    }
}
