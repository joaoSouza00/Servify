package com.servify.storage;

/** Abstração do provedor de imagens (ADR-003). Trocar de provedor é escrever outra implementação. */
public interface ImageStorage {

    StoredImage upload(byte[] content, ImageType type, String folder);

    void delete(String publicId);
}
