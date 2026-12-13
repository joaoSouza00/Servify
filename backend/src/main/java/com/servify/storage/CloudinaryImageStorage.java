package com.servify.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/** Armazenamento no Cloudinary (ADR-003). */
class CloudinaryImageStorage implements ImageStorage {

    private final Cloudinary cloudinary;

    CloudinaryImageStorage(String cloudinaryUrl) {
        this.cloudinary = new Cloudinary(cloudinaryUrl);
    }

    @Override
    public StoredImage upload(byte[] content, ImageType type, String folder) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(content, ObjectUtils.asMap(
                    "folder", "servify/" + folder,
                    "resource_type", "image"));
            return new StoredImage((String) result.get("secure_url"), (String) result.get("public_id"));
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao enviar a imagem ao Cloudinary", e);
        }
    }

    @Override
    public void delete(String publicId) {
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao remover a imagem do Cloudinary", e);
        }
    }
}
