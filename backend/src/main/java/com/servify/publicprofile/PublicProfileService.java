package com.servify.publicprofile;

import com.servify.post.PostService;
import com.servify.post.dto.PostSummary;
import com.servify.provider.ProviderNotFoundException;
import com.servify.provider.ProviderProfile;
import com.servify.provider.ProviderProfileRepository;
import com.servify.publicprofile.dto.PublicProfileResponse;
import com.servify.shared.web.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US08 — Perfil público. Fica acessível pelo link mesmo com o perfil incompleto:
 * a RN05 só tira o prestador da busca e do feed.
 */
@Service
public class PublicProfileService {

    static final int MAX_PAGE_SIZE = 30;

    private final ProviderProfileRepository profileRepository;
    private final PostService postService;

    public PublicProfileService(ProviderProfileRepository profileRepository, PostService postService) {
        this.profileRepository = profileRepository;
        this.postService = postService;
    }

    @Transactional(readOnly = true)
    public PublicProfileResponse get(String slug) {
        ProviderProfile profile = find(slug);
        return PublicProfileResponse.from(profile, postService.countByProvider(profile.getUserId()));
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummary> listPosts(String slug, int page, int size) {
        ProviderProfile profile = find(slug);
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE));
        return PageResponse.from(postService.listSummariesByProvider(profile.getUserId(), pageable));
    }

    private ProviderProfile find(String slug) {
        return profileRepository.findPublicBySlug(slug).orElseThrow(ProviderNotFoundException::new);
    }
}
