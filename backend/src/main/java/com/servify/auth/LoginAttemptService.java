package com.servify.auth;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import org.springframework.stereotype.Service;

/**
 * RNF04: no máximo 5 tentativas de login erradas por e-mail a cada 15 minutos
 * (janela deslizante). Os dados ficam só em memória (ADR-002): o contador
 * não precisa sobreviver a um reinício e evita escrita no banco a cada login.
 */
@Service
public class LoginAttemptService {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final Clock clock;

    /** E-mail → horários das falhas dentro da janela. Entradas paradas somem sozinhas. */
    private final Cache<String, Deque<Instant>> failures = Caffeine.newBuilder()
            .expireAfterWrite(WINDOW)
            .maximumSize(100_000)
            .build();

    public LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    /** Lança 429 se o e-mail já atingiu o limite de falhas na janela atual. */
    public void checkAllowed(String email) {
        Instant now = clock.instant();
        Deque<Instant> recent = failures.asMap().computeIfPresent(email, (key, times) -> prune(times, now));
        if (recent != null && recent.size() >= MAX_FAILURES) {
            Instant unlocksAt = recent.peekFirst().plus(WINDOW);
            throw new TooManyLoginAttemptsException(Duration.between(now, unlocksAt));
        }
    }

    public void registerFailure(String email) {
        Instant now = clock.instant();
        failures.asMap().compute(email, (key, times) -> {
            Deque<Instant> recent = times == null ? new ArrayDeque<>() : prune(times, now);
            if (recent == null) {
                recent = new ArrayDeque<>();
            }
            recent.addLast(now);
            return recent;
        });
    }

    /** Login bem-sucedido zera o contador. */
    public void reset(String email) {
        failures.invalidate(email);
    }

    /** Remove as falhas que já saíram da janela. Devolve null (remove a entrada) se não sobrar nenhuma. */
    private static Deque<Instant> prune(Deque<Instant> times, Instant now) {
        Instant windowStart = now.minus(WINDOW);
        while (!times.isEmpty() && !times.peekFirst().isAfter(windowStart)) {
            times.removeFirst();
        }
        return times.isEmpty() ? null : times;
    }
}
