package com.servify.review.dto;

import java.math.BigDecimal;
import java.util.List;

/** Resumo da aba Avaliações (RF18): média, total e quantas avaliações há de 5 a 1 estrela. */
public record RatingSummary(BigDecimal ratingAvg, int ratingCount, List<StarCount> distribution) {

    public record StarCount(int stars, long count) {
    }
}
