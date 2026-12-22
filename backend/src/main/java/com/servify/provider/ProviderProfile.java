package com.servify.provider;

import com.servify.category.Category;
import com.servify.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "provider_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProviderProfile {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(nullable = false, length = 120, unique = true)
    private String slug;

    @Column(name = "professional_name", nullable = false, length = 100)
    private String professionalName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String neighborhood;

    @Column(length = 14)
    private String whatsapp;

    @Column(length = 500)
    private String bio;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "avatar_public_id", length = 200)
    private String avatarPublicId;

    @Column(name = "rating_avg", nullable = false, precision = 2, scale = 1)
    private BigDecimal ratingAvg = new BigDecimal("0.0");

    @Column(name = "rating_count", nullable = false)
    private Integer ratingCount = 0;

    @Column(nullable = false)
    private boolean completed;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    ProviderProfile(UUID userId) {
        this.userId = userId;
    }

    void update(String slug, String professionalName, Category category, String city,
            String neighborhood, String whatsapp, String bio) {
        this.slug = slug;
        this.professionalName = professionalName;
        this.category = category;
        this.city = city;
        this.neighborhood = neighborhood;
        this.whatsapp = whatsapp;
        this.bio = bio;
        this.completed = isComplete();
    }

    void changeAvatar(String url, String publicId) {
        this.avatarUrl = url;
        this.avatarPublicId = publicId;
        this.completed = isComplete();
    }

    public void anonymize(String placeholderSlug) {
        this.slug = placeholderSlug;
        this.professionalName = User.REMOVED_NAME;
        this.category = null;
        this.city = null;
        this.neighborhood = null;
        this.whatsapp = null;
        this.bio = null;
        this.avatarUrl = null;
        this.avatarPublicId = null;
        this.completed = false;
    }

    /** RN05: foto, categoria, cidade e WhatsApp. */
    private boolean isComplete() {
        return avatarUrl != null && category != null && city != null && whatsapp != null;
    }
}
