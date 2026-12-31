package com.servify.demo;

import com.servify.auth.AuthService;
import com.servify.auth.dto.RegisterRequest;
import com.servify.auth.token.TokenService;
import com.servify.category.CategoryRepository;
import com.servify.chat.ConversationService;
import com.servify.demo.DemoCatalog.Provider;
import com.servify.like.PostLikeService;
import com.servify.post.PostService;
import com.servify.post.dto.CreatePostRequest;
import com.servify.post.dto.PostResponse;
import com.servify.provider.ProviderProfileService;
import com.servify.provider.dto.ProviderProfileRequest;
import com.servify.review.ReviewService;
import com.servify.review.dto.ReviewRequest;
import com.servify.user.Role;
import com.servify.user.User;
import com.servify.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Cria prestadores, publicações, clientes e avaliações fictícios quando DEMO_DATA=true.
 * Passa pelos mesmos serviços da API, então as regras de negócio valem também aqui.
 * Não recria nada se a conta de demonstração já existir. Cria tudo ou nada: se um envio de foto
 * falhar, nenhuma conta fica pela metade no banco.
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
    private final ConversationService conversationService;
    private final PostLikeService likeService;
    private final JdbcTemplate jdbc;
    private final EntityManager entityManager;
    private final TransactionTemplate transaction;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String configuredPassword;

    public DemoDataSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            AuthService authService,
            ProviderProfileService profileService,
            PostService postService,
            ReviewService reviewService,
            ConversationService conversationService,
            PostLikeService likeService,
            JdbcTemplate jdbc,
            EntityManager entityManager,
            PlatformTransactionManager transactionManager,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            @Value("${servify.demo-data.password:}") String configuredPassword) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.authService = authService;
        this.profileService = profileService;
        this.postService = postService;
        this.reviewService = reviewService;
        this.conversationService = conversationService;
        this.likeService = likeService;
        this.jdbc = jdbc;
        this.entityManager = entityManager;
        this.transaction = new TransactionTemplate(transactionManager);
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.configuredPassword = configuredPassword;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        if (userRepository.existsByEmail(DemoCatalog.CLIENT_EMAIL)) {
            updatePasswords();
            return;
        }
        log.info("Criando dados de demonstração...");
        try {
            transaction.executeWithoutResult(status -> createAll());
        } catch (RuntimeException e) {
            // A demonstração é opcional: sem ela a API continua no ar e tenta de novo na próxima vez que subir.
            log.error("Não foi possível criar os dados de demonstração.", e);
        }
    }

    /** Trocar DEMO_PASSWORD vale também para as contas que já existem, e encerra as sessões abertas nelas. */
    private void updatePasswords() {
        if (configuredPassword.isBlank()) {
            return;
        }
        boolean current = userRepository.findByEmailAndDeletedAtIsNull(DemoCatalog.CLIENT_EMAIL)
                .map(user -> passwordEncoder.matches(configuredPassword, user.getPasswordHash()))
                .orElse(false);
        if (current) {
            return;
        }
        String hash = passwordEncoder.encode(configuredPassword);
        transaction.executeWithoutResult(status -> demoEmails()
                .flatMap(email -> userRepository.findByEmailAndDeletedAtIsNull(email).stream())
                .forEach(user -> {
                    user.changePassword(hash);
                    tokenService.revokeAll(user.getId());
                }));
        log.info("Senha das contas de demonstração atualizada.");
    }

    private static Stream<String> demoEmails() {
        return Stream.concat(
                DemoCatalog.PROVIDERS.stream().map(Provider::email),
                DemoCatalog.CLIENTS.stream().map(DemoCatalog.Client::email));
    }

    private void createAll() {
        // Sem DEMO_PASSWORD, os perfis existem só para consulta: ninguém entra nessas contas.
        String password = configuredPassword.isBlank() ? UUID.randomUUID().toString() : configuredPassword;
        List<UUID> providers = new ArrayList<>();
        List<String> slugs = new ArrayList<>();
        for (Provider provider : DemoCatalog.PROVIDERS) {
            UUID userId = register(provider.name(), provider.email(), password, Role.PROVIDER).getId();
            providers.add(userId);
            slugs.add(createProfile(userId, provider));
        }
        List<UUID> clients = DemoCatalog.CLIENTS.stream()
                .map(client -> register(client.name(), client.email(), password, Role.CLIENT).getId())
                .toList();
        for (DemoCatalog.Review review : DemoCatalog.REVIEWS) {
            UUID id = reviewService.create(clients.get(review.client()), slugs.get(review.provider()),
                    new ReviewRequest(review.rating(), review.comment())).id();
            backdate("reviews", id, review.daysAgo());
        }
        likePosts(providers, clients);
        for (DemoCatalog.Chat chat : DemoCatalog.CHATS) {
            createChat(chat, clients.get(chat.client()), providers.get(chat.provider()), slugs.get(chat.provider()));
        }

        log.info("Dados de demonstração criados: {} prestadores, {} clientes, {} avaliações e {} conversas.",
                slugs.size(), clients.size(), DemoCatalog.REVIEWS.size(), DemoCatalog.CHATS.size());
    }

    private String createProfile(UUID userId, Provider provider) {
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

    /** Quantidades diferentes de curtidas, sempre iguais a cada carga. */
    private void likePosts(List<UUID> providers, List<UUID> clients) {
        int index = 0;
        for (UUID provider : providers) {
            for (PostResponse post : postService.listByProvider(provider)) {
                int likes = index++ % (clients.size() + 1);
                clients.subList(0, likes).forEach(client -> likeService.like(client, post.id()));
            }
        }
    }

    private void createChat(DemoCatalog.Chat chat, UUID clientId, UUID providerId, String slug) {
        List<DemoCatalog.Line> lines = chat.lines();
        UUID conversationId = conversationService.start(clientId, slug, lines.getFirst().text());
        for (DemoCatalog.Line line : lines.subList(1, lines.size())) {
            conversationService.send(line.fromClient() ? clientId : providerId, conversationId, line.text());
        }
        entityManager.flush();
        // Mantém a ordem das mensagens e as leituras, só leva tudo para o passado.
        jdbc.update("UPDATE messages SET created_at = created_at - make_interval(mins => ?) WHERE conversation_id = ?",
                chat.minutesAgo(), conversationId);
        jdbc.update("UPDATE conversations SET last_message_at = last_message_at - make_interval(mins => ?), "
                + "client_last_read_at = client_last_read_at - make_interval(mins => ?), "
                + "provider_last_read_at = provider_last_read_at - make_interval(mins => ?) WHERE id = ?",
                chat.minutesAgo(), chat.minutesAgo(), chat.minutesAgo(), conversationId);
    }

    private User register(String name, String email, String password, Role role) {
        return authService.register(new RegisterRequest(name, email, password, role)).user();
    }

    /** Espalha as datas, para o feed e as avaliações não parecerem criados no mesmo minuto. */
    private void backdate(String table, UUID id, int daysAgo) {
        entityManager.flush();
        jdbc.update("UPDATE " + table + " SET created_at = now() - make_interval(days => ?, hours => ?), "
                + "updated_at = now() - make_interval(days => ?, hours => ?) WHERE id = ?",
                daysAgo, id.hashCode() & 7, daysAgo, id.hashCode() & 7, id);
    }
}
