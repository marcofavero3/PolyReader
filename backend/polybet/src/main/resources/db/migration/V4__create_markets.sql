-- ============================================================
-- V4: Criação da tabela markets
-- ============================================================

CREATE TABLE markets (
    id                       UUID            NOT NULL,
    polymarket_condition_id  VARCHAR(100)    NOT NULL,  -- condition_id da API Gamma
    question                 TEXT            NOT NULL,
    category                 VARCHAR(30)     NOT NULL DEFAULT 'OTHER',
    current_price_yes        NUMERIC(10, 6)  NOT NULL DEFAULT 0,  -- 0.0 a 1.0
    current_price_no         NUMERIC(10, 6)  NOT NULL DEFAULT 0,
    volume_24h               NUMERIC(20, 2)  NOT NULL DEFAULT 0,
    total_liquidity          NUMERIC(20, 2)  NOT NULL DEFAULT 0,
    spread                   NUMERIC(10, 6)  NOT NULL DEFAULT 0,
    end_date                 TIMESTAMPTZ,
    active                   BOOLEAN         NOT NULL DEFAULT TRUE,
    resolved                 BOOLEAN         NOT NULL DEFAULT FALSE,
    resolution_value         VARCHAR(5),     -- 'YES', 'NO' ou NULL
    last_synced_at           TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_markets                        PRIMARY KEY (id),
    CONSTRAINT uq_markets_condition_id           UNIQUE (polymarket_condition_id),
    CONSTRAINT ck_markets_category               CHECK (category IN (
        'POLITICS', 'SPORTS', 'CRYPTO', 'ECONOMY',
        'CULTURE', 'TECH', 'FINANCE', 'CLIMATE', 'OTHER'
    )),
    CONSTRAINT ck_markets_resolution_value       CHECK (resolution_value IN ('YES', 'NO') OR resolution_value IS NULL),
    CONSTRAINT ck_markets_price_yes              CHECK (current_price_yes BETWEEN 0 AND 1),
    CONSTRAINT ck_markets_price_no               CHECK (current_price_no BETWEEN 0 AND 1)
);

CREATE INDEX idx_markets_condition_id    ON markets (polymarket_condition_id);
CREATE INDEX idx_markets_category_active ON markets (category, active);
CREATE INDEX idx_markets_volume_24h_desc ON markets (volume_24h DESC) WHERE active = TRUE;
CREATE INDEX idx_markets_end_date        ON markets (end_date) WHERE active = TRUE;

COMMENT ON TABLE  markets               IS 'Mercados de predição do Polymarket';
COMMENT ON COLUMN markets.polymarket_condition_id IS 'condition_id da API Gamma — chave externa';
COMMENT ON COLUMN markets.current_price_yes       IS 'Probabilidade implícita YES (0.0 a 1.0)';
