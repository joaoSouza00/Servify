-- Avaliações de prestadores (RF15). Ver docs/modelo-dados.md, seção 3.6.
CREATE TABLE reviews (
    id          uuid         PRIMARY KEY,
    provider_id uuid         NOT NULL REFERENCES provider_profiles (user_id),
    client_id   uuid         NOT NULL REFERENCES users (id),
    rating      smallint     NOT NULL,
    comment     varchar(500),
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),

    -- RN14: uma avaliação por cliente para cada prestador.
    CONSTRAINT uk_reviews_client_provider UNIQUE (client_id, provider_id),
    -- RN15
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_not_self CHECK (client_id <> provider_id)
);

-- Lista de avaliações do prestador, das mais recentes para as mais antigas (RF17).
CREATE INDEX ix_reviews_provider_created_at ON reviews (provider_id, created_at DESC);
