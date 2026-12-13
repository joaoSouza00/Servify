-- Publicações do portfólio (RF11). Ver docs/modelo-dados.md, seções 3.4 e 3.5.
CREATE TABLE posts (
    id          uuid          PRIMARY KEY,
    provider_id uuid          NOT NULL REFERENCES provider_profiles (user_id),
    category_id smallint      NOT NULL REFERENCES categories (id),
    description varchar(1000) NOT NULL,
    price_min   numeric(10,2),
    price_max   numeric(10,2),
    created_at  timestamptz   NOT NULL DEFAULT now(),
    updated_at  timestamptz   NOT NULL DEFAULT now(),
    deleted_at  timestamptz,

    CONSTRAINT ck_posts_description_length CHECK (char_length(description) >= 10),
    CONSTRAINT ck_posts_price_min CHECK (price_min >= 0),
    CONSTRAINT ck_posts_price_max CHECK (price_max >= 0),
    CONSTRAINT ck_posts_price_range CHECK (price_min IS NULL OR price_max IS NULL OR price_min <= price_max)
);

-- Feed (RF13) e portfólio no perfil (RF09), ignorando as publicações excluídas (RN12).
CREATE INDEX ix_posts_created_at ON posts (created_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX ix_posts_provider_created_at ON posts (provider_id, created_at DESC) WHERE deleted_at IS NULL;

CREATE TABLE post_images (
    id        uuid         PRIMARY KEY,
    post_id   uuid         NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    position  smallint     NOT NULL,
    url       varchar(500) NOT NULL,
    public_id varchar(200) NOT NULL,

    -- RN08: no máximo 5 imagens, na ordem definida pelo prestador.
    CONSTRAINT ck_post_images_position CHECK (position BETWEEN 0 AND 4),
    CONSTRAINT uk_post_images_post_position UNIQUE (post_id, position)
);
