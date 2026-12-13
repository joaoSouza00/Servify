package com.servify.provider;

import java.text.Normalizer;
import java.util.Locale;

/** RN06: "Carlos Reformas" → "carlos-reformas". */
final class SlugGenerator {

    private static final int MAX_LENGTH = 100;

    private SlugGenerator() {
    }

    static String fromName(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
        if (slug.length() > MAX_LENGTH) {
            slug = slug.substring(0, MAX_LENGTH).replaceAll("-+$", "");
        }
        return slug.isEmpty() ? "prestador" : slug;
    }
}
