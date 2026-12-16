package com.servify.shared.web;

import org.springframework.data.domain.PageRequest;

public final class PageRequests {

    private PageRequests() {
    }

    /** Página a partir dos parâmetros da URL, com o tamanho limitado (RNF08). */
    public static PageRequest of(int page, int size, int maxSize) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, maxSize));
    }
}
