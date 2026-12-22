-- Mensagens entre cliente e prestador (US16). Uma conversa por par cliente-prestador (RN24).
CREATE TABLE conversations (
    id                    uuid         PRIMARY KEY,
    client_id             uuid         NOT NULL REFERENCES users (id),
    provider_id           uuid         NOT NULL REFERENCES users (id),
    last_message_at       timestamptz  NOT NULL,
    last_message_preview  varchar(200) NOT NULL,
    last_sender_id        uuid         NOT NULL REFERENCES users (id),
    client_last_read_at   timestamptz,
    provider_last_read_at timestamptz,
    created_at            timestamptz  NOT NULL DEFAULT now(),

    CONSTRAINT uk_conversations_pair UNIQUE (client_id, provider_id)
);

-- Lista de conversas de cada lado, da mais recente para a mais antiga.
CREATE INDEX ix_conversations_client ON conversations (client_id, last_message_at DESC);
CREATE INDEX ix_conversations_provider ON conversations (provider_id, last_message_at DESC);

CREATE TABLE messages (
    id              uuid          PRIMARY KEY,
    conversation_id uuid          NOT NULL REFERENCES conversations (id),
    sender_id       uuid          NOT NULL REFERENCES users (id),
    body            varchar(1000) NOT NULL,
    created_at      timestamptz   NOT NULL
);

CREATE INDEX ix_messages_conversation ON messages (conversation_id, created_at DESC);
