-- Usuários da plataforma (RF01). Ver docs/modelo-dados.md, seção 3.1.
CREATE TABLE users (
    id            uuid         PRIMARY KEY,
    name          varchar(100) NOT NULL,
    email         varchar(254) NOT NULL,
    password_hash varchar(100) NOT NULL,
    role          varchar(10)  NOT NULL,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_at    timestamptz  NOT NULL DEFAULT now(),
    deleted_at    timestamptz,

    CONSTRAINT uk_users_email UNIQUE (email),
    -- RN01: a aplicação grava o e-mail em minúsculo; o banco garante isso.
    CONSTRAINT ck_users_email_lowercase CHECK (email = lower(email)),
    -- RN03: tipos de conta do MVP.
    CONSTRAINT ck_users_role CHECK (role IN ('CLIENT', 'PROVIDER'))
);
