package com.servify.like;

import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface PostLikeRepository extends Repository<PostLike, PostLike.Key> {

    /** Dois toques seguidos não dão erro: a segunda inserção é ignorada (RN28). */
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO post_likes (post_id, user_id) VALUES (:postId, :userId)
            ON CONFLICT DO NOTHING
            """)
    void like(UUID postId, UUID userId);

    @Modifying
    @Query("delete from PostLike l where l.postId = :postId and l.userId = :userId")
    void unlike(UUID postId, UUID userId);

    @Modifying
    @Query("delete from PostLike l where l.userId = :userId")
    void deleteAllByUser(UUID userId);

    long countByPostId(UUID postId);

    boolean existsByPostIdAndUserId(UUID postId, UUID userId);
}
