package com.servify.like;

import com.servify.like.dto.LikeStatus;
import com.servify.post.PostService;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostLikeService {

    private final PostLikeRepository likeRepository;
    private final PostService postService;

    public PostLikeService(PostLikeRepository likeRepository, PostService postService) {
        this.likeRepository = likeRepository;
        this.postService = postService;
    }

    @Transactional
    public LikeStatus like(UUID userId, UUID postId) {
        postService.requireVisible(postId);
        likeRepository.like(postId, userId);
        return new LikeStatus(likeRepository.countByPostId(postId), true);
    }

    @Transactional
    public LikeStatus unlike(UUID userId, UUID postId) {
        postService.requireVisible(postId);
        likeRepository.unlike(postId, userId);
        return new LikeStatus(likeRepository.countByPostId(postId), false);
    }

    /** {@code userId} é nulo para visitantes, que só veem o total. */
    @Transactional(readOnly = true)
    public LikeStatus status(UUID userId, UUID postId) {
        postService.requireVisible(postId);
        boolean likedByMe = userId != null && likeRepository.existsByPostIdAndUserId(postId, userId);
        return new LikeStatus(likeRepository.countByPostId(postId), likedByMe);
    }

    @Transactional
    public void deleteAllByUser(UUID userId) {
        likeRepository.deleteAllByUser(userId);
    }
}
