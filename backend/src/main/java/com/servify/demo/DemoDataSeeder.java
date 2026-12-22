package com.servify.demo;

import com.servify.auth.AuthService;
import com.servify.auth.dto.RegisterRequest;
import com.servify.category.CategoryRepository;
import com.servify.demo.DemoCatalog.Provider;
import com.servify.post.PostService;
import com.servify.post.dto.CreatePostRequest;
import com.servify.provider.ProviderProfileService;
import com.servify.provider.dto.ProviderProfileRequest;
import com.servify.review.ReviewService;
import com.servify.review.dto.ReviewRequest;
import com.servify.user.Role;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Cria prestadores, publicações, clientes e avaliações fictícios quando DEMO_DATA=true.
 * Passa pelos mesmos serviços da API, então as regras de negócio valem também aqui.
 * Não faz nada se a conta de demonstração já existir.
 */
@Component
@ConditionalOnProperty(name = "servify.demo-data.enabled", havingValue = "true")
public class DemoDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final AuthService authService;
    private final ProviderProfileService profileService;
    private final PostService postService;
    private final ReviewService reviewService;
    private final JdbcTemplate jdbc;

    public DemoDataSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            AuthService authService,
            ProviderProfileService profileService,
            PostService postService,
            ReviewService reviewService,
            JdbcTemplate jdbc) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.authService = authService;
        this.profileService = profileService;
        this.postService = postService;
        this.reviewService = reviewService;
        this.jdbc = jdbc;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        if (userRepository.existsByEmail(DemoCatalog.CLIENT_EMAIL)) {
            return;
        }
        log.info("Criando dados de demonstração...");

        List<String> slugs = new ArrayList<>();
        for (Provider provider : DemoCatalog.PROVIDERS) {
            slugs.add(createProvider(provider));
        }
        List<UUID> clients = DemoCatalog.CLIENTS.stream()
                .map(client -> register(client.name(), client.email(), Role.CLIENT).getId())
                .toList();
        for (DemoCatalog.Review review : DemoCatalog.REVIEWS) {
            UUID id = reviewService.create(clients.get(review.client()), slugs.get(review.provider()),
                    new ReviewRequest(review.rating(), review.comment())).id();
            backdate("reviews", id, review.daysAgo());
        }

        log.info("Dados de demonstração criados: {} prestadores, {} clientes e {} avaliações.",
                slugs.size(), clients.size(), DemoCatalog.REVIEWS.size());
    }

    private String createProvider(Provider provider) {
        UUID userId = register(provider.name(), provider.email(), Role.PROVIDER).getId();
        short categoryId = categoryRepository.findBySlug(provider.categorySlug())
                .orElseThrow(() -> new IllegalStateException("Categoria inexistente: " + provider.categorySlug()))
                .getId();

        String slug = profileService.save(userId, new ProviderProfileRequest(
                provider.professionalName(), categoryId, provider.city(), provider.neighborhood(),
                provider.whatsapp(), provider.bioWithNotice())).slug();
        profileService.changeAvatar(userId, DemoImage.of("avatares/" + provider.avatar()));

        for (DemoCatalog.Post post : provider.posts()) {
            UUID postId = postService.create(userId,
                    new CreatePostRequest(post.description(), categoryId, post.priceMin(), post.priceMax()),
                    List.of(DemoImage.of("fotos/" + post.photo()))).id();
            backdate("posts", postId, post.daysAgo());
        }
        return slug;
    }

    private User register(String name, String email, Role role) {
        return authService.register(new RegisterRequest(name, email, DemoCatalog.PASSWORD, role)).user();
    }

    /** Espalha as datas, para o feed e as avaliações não parecerem criados no mesmo minuto. */
    private void backdate(String table, UUID id, int daysAgo) {
        jdbc.update("UPDATE " + table + " SET created_at = now() - make_interval(days => ?, hours => ?), "
                + "updated_at = now() - make_interval(days => ?, hours => ?) WHERE id = ?",
                daysAgo, id.hashCode() & 7, daysAgo, id.hashCode() & 7, id);
    }
}
