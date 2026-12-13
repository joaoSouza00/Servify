package com.servify.storage;

import static org.assertj.core.api.Assertions.assertThat;

import com.servify.TestImages;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ImageTypeTests {

    @Test
    void reconheceOsFormatosAceitos() {
        assertThat(ImageType.detect(TestImages.jpeg())).contains(ImageType.JPEG);
        assertThat(ImageType.detect(TestImages.png())).contains(ImageType.PNG);
        assertThat(ImageType.detect(TestImages.webp())).contains(ImageType.WEBP);
    }

    @Test
    void recusaOutrosArquivosMesmoComExtensaoDeImagem() {
        assertThat(ImageType.detect("GIF89a".getBytes(StandardCharsets.US_ASCII))).isEmpty();
        assertThat(ImageType.detect("<svg></svg>".getBytes(StandardCharsets.US_ASCII))).isEmpty();
        assertThat(ImageType.detect(new byte[] {(byte) 0xFF})).isEmpty();
    }
}
