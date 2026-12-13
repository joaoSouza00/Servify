package com.servify.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Armazenamento em pasta local, para desenvolvimento sem Cloudinary e para os testes.
 * Os arquivos são servidos em {@code /uploads/**} (ver {@link StorageConfig}).
 */
class LocalImageStorage implements ImageStorage {

    static final String URL_PREFIX = "/uploads/";

    private final Path baseDir;

    LocalImageStorage(Path baseDir) {
        this.baseDir = baseDir.toAbsolutePath().normalize();
    }

    @Override
    public StoredImage upload(byte[] content, ImageType type, String folder) {
        String publicId = folder + "/" + UUID.randomUUID() + "." + type.extension();
        try {
            Path target = baseDir.resolve(publicId);
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao salvar a imagem", e);
        }
        return new StoredImage(URL_PREFIX + publicId, publicId);
    }

    @Override
    public void delete(String publicId) {
        try {
            Files.deleteIfExists(baseDir.resolve(publicId).normalize());
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao remover a imagem", e);
        }
    }
}
