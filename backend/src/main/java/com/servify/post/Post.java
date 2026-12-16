package com.servify.post;

import com.servify.category.Category;
import com.servify.provider.ProviderProfile;
import com.servify.storage.StoredImage;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false, updatable = false)
    private ProviderProfile provider;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "price_min", precision = 10, scale = 2)
    private BigDecimal priceMin;

    @Column(name = "price_max", precision = 10, scale = 2)
    private BigDecimal priceMax;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<PostImage> images = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    Post(ProviderProfile provider, Category category, String description, BigDecimal priceMin, BigDecimal priceMax) {
        this.provider = provider;
        this.category = category;
        this.description = description;
        this.priceMin = priceMin;
        this.priceMax = priceMax;
    }

    boolean isOwnedBy(UUID userId) {
        return provider.getUserId().equals(userId);
    }

    void update(Category category, String description, BigDecimal priceMin, BigDecimal priceMax) {
        this.category = category;
        this.description = description;
        this.priceMin = priceMin;
        this.priceMax = priceMax;
    }

    void markDeleted(Instant when) {
        this.deletedAt = when;
    }

    void clearImages() {
        images.clear();
    }

    /** A ordem da lista é a ordem definida pelo prestador; a primeira imagem é a capa (RN08). */
    void addImages(List<StoredImage> stored) {
        for (int i = 0; i < stored.size(); i++) {
            images.add(new PostImage(this, (short) i, stored.get(i).url(), stored.get(i).publicId()));
        }
    }
}
