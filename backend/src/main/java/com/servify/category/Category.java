package com.servify.category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Profissões fixas, carregadas por migration (RN23). */
@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {

    @Id
    private Short id;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(nullable = false, length = 60)
    private String slug;

    /** Sinônimos separados por vírgula, usados na busca e no campo de escolha. */
    @Column(nullable = false, length = 300)
    private String keywords;

    /** Aparece como atalho no feed. */
    @Column(nullable = false)
    private boolean featured;
}
