package com.servify;

import java.util.Arrays;
import org.springframework.mock.web.MockMultipartFile;

/** Arquivos falsos com a assinatura ("magic bytes") de cada formato. */
public final class TestImages {

    private TestImages() {
    }

    public static byte[] png() {
        return withPadding(new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'});
    }

    public static byte[] jpeg() {
        return withPadding(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0});
    }

    public static byte[] webp() {
        return withPadding(new byte[] {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'});
    }

    public static MockMultipartFile file(String part, String name, byte[] content) {
        return new MockMultipartFile(part, name, "image/*", content);
    }

    private static byte[] withPadding(byte[] signature) {
        return Arrays.copyOf(signature, 64);
    }
}
