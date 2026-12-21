package com.servify.search;

import java.math.BigDecimal;

/** Projeção da consulta nativa; os nomes batem com os aliases entre aspas do SQL. */
public interface SearchRow {

    String getSlug();

    String getProfessionalName();

    String getAvatarUrl();

    String getCategoryName();

    String getCity();

    String getNeighborhood();

    BigDecimal getRatingAvg();

    Integer getRatingCount();

    String getCoverUrl();
}
