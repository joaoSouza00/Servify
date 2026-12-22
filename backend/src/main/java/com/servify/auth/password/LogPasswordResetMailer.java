package com.servify.auth.password;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Usado enquanto não há provedor de e-mail configurado: o link aparece no log do backend. */
class LogPasswordResetMailer implements PasswordResetMailer {

    private static final Logger log = LoggerFactory.getLogger(LogPasswordResetMailer.class);

    @Override
    public void sendResetLink(String email, String name, String link) {
        log.info("Redefinição de senha solicitada para {}. Link: {}", email, link);
    }
}
