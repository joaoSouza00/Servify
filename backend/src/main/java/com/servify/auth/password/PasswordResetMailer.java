package com.servify.auth.password;

public interface PasswordResetMailer {

    void sendResetLink(String email, String name, String link);
}
