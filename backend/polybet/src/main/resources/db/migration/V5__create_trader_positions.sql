-- ============================================================
-- V5: Criação da tabela trader_positions
-- ============================================================

CREATE TABLE trader_positions (
    id               UUID            NOT NULL,
    trader_id        UUID            NOT NULL,
    market_id        UUID            NOT NULL,
    side             VARCHAR(5)      NOT NULL,   -- 'YES' ou 'NO'
    entry_price      NUMERIC(10, 6)  NOT NULL,
    current_price    NUMERIC(10, 6)  NOT NULL,
    invested_amount  NUMERIC(20, 2)  NOT NULL,
    current_profit   NUMERIC(20, 2)  NOT NULL DEFAULT 0,
    current_roi      NUMERIC(10, 6)  NOT NULL DEFAULT 0,
    confidence_level VARCHAR(10)     NOT NULL DEFAULT 'MEDIUM',
    open             BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_trader_positions            PRIMARY KEY (id),
    CONSTRAINT fk_trader_positions_trader     FOREIGN KEY (trader_id)
                                                  REFERENCES traders(id),
    CONSTRAINT fk_trader_positions_market     FOREIGN KEY (market_id)
                                                  REFERENCES markets(id),
    CONSTRAINT ck_trader_positions_side       CHECK (side IN ('YES', 'NO')),
    CONSTRAINT ck_trader_positions_confidence CHECK (confidence_level IN ('HIGH', 'MEDIUM', 'LOW'))
);

CREATE INDEX idx_trader_positions_trader_open ON trader_positions (trader_id, open);
CREATE INDEX idx_trader_positions_market_open ON trader_positions (market_id, open);
CREATE INDEX idx_trader_positions_created_at  ON trader_positions (created_at DESC);

COMMENT ON TABLE  trader_positions                IS 'Posições abertas e fechadas de traders em mercados';
COMMENT ON COLUMN trader_positions.confidence_level IS 'HIGH/MEDIUM/LOW baseado no investido vs média do trader';
