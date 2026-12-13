package com.servify.storage;

import com.servify.shared.exception.InvalidFieldException;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.springframework.web.multipart.MultipartFile;

/** RN08: JPEG, PNG ou WEBP, com até 5 MB. */
public final class ImageValidator {

    public static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    private ImageValidator() {
    }

    /** Lê e valida o arquivo. O {@code field} é o nome do campo usado na mensagem de erro. */
    public static ValidImage validate(MultipartFile file, String field) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFieldException(field, "Envie uma imagem.");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFieldException(field, "Cada imagem deve ter no máximo 5 MB.");
        }
        byte[] content = read(file);
        ImageType type = ImageType.detect(content)
                .orElseThrow(() -> new InvalidFieldException(field, "Formato inválido. Use JPEG, PNG ou WEBP."));
        return new ValidImage(content, type);
    }

    public record ValidImage(byte[] content, ImageType type) {
    }

    private static byte[] read(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao ler a imagem enviada", e);
        }
    }
}
