-- Perfil profissional do prestador (RF08). Ver docs/modelo-dados.md, seção 3.2.
CREATE TABLE provider_profiles (
    user_id           uuid         PRIMARY KEY REFERENCES users (id),
    slug              varchar(120) NOT NULL,
    professional_name varchar(100) NOT NULL,
    category_id       smallint     REFERENCES categories (id),
    city              varchar(100),
    neighborhood      varchar(100),
    whatsapp          varchar(14),
    bio               varchar(500),
    avatar_url        varchar(500),
    avatar_public_id  varchar(200),
    rating_avg        numeric(2,1) NOT NULL DEFAULT 0,
    rating_count      integer      NOT NULL DEFAULT 0,
    completed         boolean      NOT NULL DEFAULT false,
    created_at        timestamptz  NOT NULL DEFAULT now(),
    updated_at        timestamptz  NOT NULL DEFAULT now(),

    CONSTRAINT uk_provider_profiles_slug UNIQUE (slug),
    -- RN04: celular brasileiro em E.164.
    CONSTRAINT ck_provider_profiles_whatsapp CHECK (whatsapp ~ '^\+55[1-9]{2}9[0-9]{8}$'),
    CONSTRAINT ck_provider_profiles_rating_avg CHECK (rating_avg BETWEEN 0 AND 5),
    CONSTRAINT ck_provider_profiles_rating_count CHECK (rating_count >= 0)
);

-- Filtros e ordenação da busca (RF19, RN05, RN20).
CREATE INDEX ix_provider_profiles_category_city ON provider_profiles (category_id, city) WHERE completed;
CREATE INDEX ix_provider_profiles_rating ON provider_profiles (rating_avg DESC, rating_count DESC) WHERE completed;
