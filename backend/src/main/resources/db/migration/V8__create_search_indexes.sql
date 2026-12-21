-- Busca por palavra-chave sem acento e sem diferenciar maiúsculas (RN19).
-- Índices de trigramas atendem o LIKE '%termo%' usado na busca. As expressões precisam
-- ser idênticas às da consulta, senão o PostgreSQL não usa o índice.
CREATE INDEX ix_provider_profiles_name_trgm
    ON provider_profiles USING gin (f_unaccent(lower(professional_name)) gin_trgm_ops);

CREATE INDEX ix_provider_profiles_bio_trgm
    ON provider_profiles USING gin (f_unaccent(lower(coalesce(bio, ''))) gin_trgm_ops);

CREATE INDEX ix_posts_description_trgm
    ON posts USING gin (f_unaccent(lower(description)) gin_trgm_ops)
    WHERE deleted_at IS NULL;
