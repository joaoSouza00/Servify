package com.servify.demo;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.multipart.MultipartFile;

/** Foto dos dados de demonstração, lida do classpath e enviada pelos mesmos serviços do upload real. */
final class DemoImage implements MultipartFile {

    private final String filename;
    private final byte[] bytes;

    private DemoImage(String filename, byte[] bytes) {
        this.filename = filename;
        this.bytes = bytes;
    }

    static DemoImage of(String path) {
        ClassPathResource resource = new ClassPathResource("demo/" + path);
        try (InputStream in = resource.getInputStream()) {
            return new DemoImage(resource.getFilename(), in.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("Imagem de demonstração não encontrada: " + path, e);
        }
    }

    @Override
    public String getName() {
        return "images";
    }

    @Override
    public String getOriginalFilename() {
        return filename;
    }

    @Override
    public String getContentType() {
        return "image/jpeg";
    }

    @Override
    public boolean isEmpty() {
        return bytes.length == 0;
    }

    @Override
    public long getSize() {
        return bytes.length;
    }

    @Override
    public byte[] getBytes() {
        return bytes.clone();
    }

    @Override
    public InputStream getInputStream() {
        return new ByteArrayInputStream(bytes);
    }

    @Override
    public void transferTo(File dest) throws IOException {
        Files.write(dest.toPath(), bytes);
    }
}
