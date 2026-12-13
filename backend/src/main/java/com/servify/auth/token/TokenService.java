package com.servify.auth.token;

import com.servify.auth.InvalidRefreshTokenException;
import com.servify.shared.config.JwtConfig;
import com.servify.shared.config.JwtProperties;
import com.servify.user.User;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Emite, renova e revoga os tokens de sessão, conforme a ADR-002:
 * access token JWT de curta duração e refresh token opaco, guardado só como hash.
 */
@Service
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private static final int REFRESH_TOKEN_BYTES = 32; // 256 bits

    private final JwtEncoder jwtEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties properties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public TokenService(
            JwtEncoder jwtEncoder,
            RefreshTokenRepository refreshTokenRepository,
            JwtProperties properties,
            Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.properties = properties;
        this.clock = clock;
    }

    /** Resultado de uma renovação: de quem é a sessão e os tokens novos. */
    public record Refreshed(User user, IssuedTokens tokens) {
    }

    @Transactional
    public IssuedTokens issueFor(User user) {
        Instant now = clock.instant();
        return new IssuedTokens(
                createAccessToken(user, now),
                properties.accessTokenTtl(),
                createRefreshToken(user, now),
                properties.refreshTokenTtl());
    }

    /**
     * RF03 com rotação (ADR-002): o refresh token usado é revogado e um novo par é emitido.
     * Se um token já revogado for reapresentado, alguém pode tê-lo copiado:
     * todas as sessões do usuário são encerradas.
     * <p>
     * {@code noRollbackFor}: a revogação das sessões precisa ser gravada
     * mesmo com a exceção que devolve 401.
     */
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Refreshed refresh(String rawToken) {
        Instant now = clock.instant();
        RefreshToken token = refreshTokenRepository.findForUpdate(TokenHasher.sha256(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);
        User user = token.getUser();

        if (token.isRevoked()) {
            int revoked = refreshTokenRepository.revokeAllActive(user.getId(), now);
            log.warn("Refresh token revogado reutilizado; {} sessão(ões) do usuário {} encerrada(s).",
                    revoked, user.getId());
            throw new InvalidRefreshTokenException();
        }
        if (token.isExpired(now) || user.getDeletedAt() != null) {
            throw new InvalidRefreshTokenException();
        }

        token.revoke(now);
        return new Refreshed(user, issueFor(user));
    }

    /** Encerra todas as sessões do usuário (ex.: depois de trocar a senha). */
    @Transactional
    public void revokeAll(UUID userId) {
        refreshTokenRepository.revokeAllActive(userId, clock.instant());
    }

    /** RF04: revoga o refresh token da sessão. Token desconhecido é ignorado (logout é idempotente). */
    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256(rawToken))
                .ifPresent(token -> token.revoke(clock.instant()));
    }

    /** O JWT carrega só o id (sub) e o papel (role), sem dados pessoais. */
    private String createAccessToken(User user, Instant now) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(properties.accessTokenTtl()))
                .claim(JwtConfig.ROLE_CLAIM, user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String createRefreshToken(User user, Instant now) {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokenRepository.save(new RefreshToken(
                user, TokenHasher.sha256(rawToken), now.plus(properties.refreshTokenTtl())));
        return rawToken;
    }
}
