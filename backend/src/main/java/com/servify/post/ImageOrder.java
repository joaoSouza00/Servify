package com.servify.post;

import com.servify.shared.exception.InvalidFieldException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Ordem das fotos na edição. Cada item é o id de uma foto que já está na publicação
 * ou "new", que pega o próximo arquivo enviado. Ex.: [id-da-foto-2, new, id-da-foto-1].
 */
record ImageOrder(List<Slot> slots) {

    static final String NEW = "new";

    record Slot(UUID existingId, Integer newIndex) {

        boolean isNew() {
            return newIndex != null;
        }
    }

    static ImageOrder parse(List<String> tokens, Set<UUID> currentImageIds, int newFiles) {
        List<String> items = tokens == null ? List.of() : tokens;
        if (items.isEmpty()) {
            throw new InvalidFieldException("images", "Envie pelo menos uma imagem.");
        }
        if (items.size() > PostService.MAX_IMAGES) {
            throw new InvalidFieldException("images", "Envie no máximo 5 imagens.");
        }

        List<Slot> slots = new ArrayList<>();
        Set<UUID> used = new HashSet<>();
        int nextFile = 0;
        for (String item : items) {
            if (NEW.equals(item)) {
                slots.add(new Slot(null, nextFile++));
                continue;
            }
            UUID id = parseId(item);
            if (id == null || !currentImageIds.contains(id) || !used.add(id)) {
                throw new InvalidFieldException("images", "Imagem inválida. Recarregue a página e tente de novo.");
            }
            slots.add(new Slot(id, null));
        }
        if (nextFile != newFiles) {
            throw new InvalidFieldException("images", "As imagens enviadas não conferem com a ordem informada.");
        }
        return new ImageOrder(List.copyOf(slots));
    }

    private static UUID parseId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
