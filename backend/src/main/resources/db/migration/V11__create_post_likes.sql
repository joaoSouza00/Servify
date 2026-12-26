-- Curtidas das publicações (RF24). Ver docs/modelo-dados.md, seção 3.9.
CREATE TABLE post_likes (
    post_id    uuid        NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    user_id    uuid        NOT NULL REFERENCES users (id),
    created_at timestamptz NOT NULL DEFAULT now(),

    -- RN28: uma curtida por pessoa em cada publicação.
    CONSTRAINT pk_post_likes PRIMARY KEY (post_id, user_id)
);

-- Remoção das curtidas de quem exclui a conta (RN22).
CREATE INDEX ix_post_likes_user ON post_likes (user_id);
