package com.servify.storage;

/** Imagem já armazenada: o banco guarda só a URL pública e o identificador no provedor. */
public record StoredImage(String url, String publicId) {
}
