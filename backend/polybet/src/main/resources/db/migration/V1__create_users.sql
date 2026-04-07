-- ============================================================
-- V1: Criação da tabela users
-- ============================================================
-- Todos os timestamps em UTC (WITH TIME ZONE).
-- UUID como PK — nunca expomos IDs sequenciais.
-- active = false implementa o soft delete.

CREATE TABLE users (
    id             UUID         NOT NULL DEFAULT gen_random_uuid(),
    email          VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    display_name   VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'USER',
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_users              PRIMARY KEY (id),
    CONSTRAINT uq_users_email        UNIQUE (email),
    CONSTRAINT ck_users_role         CHECK (role IN ('USER', 'ADMIN'))
);

-- Índice para buscas por email (login, verificação de unicidade)
CREATE INDEX idx_users_email ON users (email);

-- Índice para filtrar usuários ativos
CREATE INDEX idx_users_active ON users (active) WHERE active = TRUE;

COMMENT ON TABLE  users              IS 'Usuários autenticados da aplicação PolyReader';
COMMENT ON COLUMN users.id           IS 'UUID gerado pela aplicação (não pelo banco)';
COMMENT ON COLUMN users.email        IS 'E-mail único — usado como login';
COMMENT ON COLUMN users.password_hash IS 'Hash BCrypt strength 12';
COMMENT ON COLUMN users.role         IS 'Papel do usuário: USER ou ADMIN';
COMMENT ON COLUMN users.active       IS 'Soft delete: false quando usuário solicita exclusão';
