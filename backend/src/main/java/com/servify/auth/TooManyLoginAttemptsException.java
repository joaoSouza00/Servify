package com.servify.auth;

import com.servify.shared.exception.BusinessException;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

/** RNF04: excesso de tentativas de login erradas para o mesmo e-mail. */
public class TooManyLoginAttemptsException extends BusinessException {

    private final Duration retryAfter;

    public TooManyLoginAttemptsException(Duration retryAfter) {
        super(HttpStatus.TOO_MANY_REQUESTS, "Muitas tentativas",
                "Muitas tentativas de login. Tente novamente em " + minutes(retryAfter) + ".");
        this.retryAfter = retryAfter;
    }

    /** Retry-After (RFC 9110): em quantos segundos o cliente pode tentar de novo. */
    @Override
    public HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(Math.max(1, retryAfter.toSeconds())));
        return headers;
    }

    private static String minutes(Duration duration) {
        long minutes = Math.max(1, (duration.toSeconds() + 59) / 60); // arredonda para cima
        return minutes == 1 ? "1 minuto" : minutes + " minutos";
    }
}
