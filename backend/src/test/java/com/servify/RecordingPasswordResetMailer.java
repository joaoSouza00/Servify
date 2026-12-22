package com.servify;

import com.servify.auth.password.PasswordResetMailer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.util.UriComponentsBuilder;

/** Guarda o último link enviado para cada e-mail, no lugar do envio de verdade. */
public class RecordingPasswordResetMailer implements PasswordResetMailer {

    private final Map<String, String> links = new ConcurrentHashMap<>();

    @Override
    public void sendResetLink(String email, String name, String link) {
        links.put(email, link);
    }

    public boolean hasLinkFor(String email) {
        return links.containsKey(email);
    }

    public String tokenFor(String email) {
        String link = links.get(email);
        if (link == null) {
            throw new IllegalStateException("Nenhum link enviado para " + email);
        }
        return UriComponentsBuilder.fromUriString(link).build().getQueryParams().getFirst("token");
    }
}
