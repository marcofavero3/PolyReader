-- ============================================================
-- V2: Criação da tabela refresh_tokens
-- ============================================================
-- Armazena hash SHA-256 do refresh token (nunca o token bruto).
-- revoked = true após logout ou rotação.
-- Limpeza de tokens expirados deve ser feita por job (Fase 5).

CREATE TABLE refresh_tokens (
    id          UUID         NOT NULL,
    token_hash  VARCHAR(64)  NOT NULL,   -- SHA-256 hex = 64 chars
    user_id     UUID         NOT NULL,
    expires_at  TIMESTAMPTZ  NOT NULL,
    revoked     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_refresh_tokens         PRIMARY KEY (id),
    CONSTRAINT uq_refresh_tokens_hash    UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_user    FOREIGN KEY (user_id)
                                             REFERENCES users(id)
                                             ON DELETE CASCADE
);

-- Índice para busca por hash (validação de token)
CREATE INDEX idx_refresh_tokens_hash    ON refresh_tokens (token_hash);

-- Índice para busca por usuário (logout global)
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);

-- Índice para limpeza de tokens expirados por job
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens (expires_at)
    WHERE revoked = FALSE;

COMMENT ON TABLE  refresh_tokens            IS 'Refresh tokens para renovação de access tokens JWT';
COMMENT ON COLUMN refresh_tokens.token_hash IS 'SHA-256 hex do token bruto — nunca o token em plain text';
COMMENT ON COLUMN refresh_tokens.revoked    IS 'True após logout ou Refresh Token Rotation';
