-- ============================================================
-- V6: Criação da tabela user_favorite_traders
-- ============================================================

CREATE TABLE user_favorite_traders (
    id         UUID        NOT NULL,
    user_id    UUID        NOT NULL,
    trader_id  UUID        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_user_favorite_traders       PRIMARY KEY (id),
    CONSTRAINT uq_user_favorite_traders       UNIQUE (user_id, trader_id),
    CONSTRAINT fk_user_favorites_user         FOREIGN KEY (user_id)
                                                  REFERENCES users(id)
                                                  ON DELETE CASCADE,
    CONSTRAINT fk_user_favorites_trader       FOREIGN KEY (trader_id)
                                                  REFERENCES traders(id)
                                                  ON DELETE CASCADE
);

CREATE INDEX idx_user_favorites_user_id ON user_favorite_traders (user_id);

COMMENT ON TABLE user_favorite_traders IS 'Relação N:N entre usuários e traders favoritos';
