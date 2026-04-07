-- ============================================================
-- V7: Criação da tabela bet_opportunities
-- ============================================================

CREATE TABLE bet_opportunities (
    id                UUID            NOT NULL,
    market_id         UUID            NOT NULL,
    side              VARCHAR(5)      NOT NULL,
    overall_score     NUMERIC(5, 2)   NOT NULL,   -- 0 a 100
    volume_score      NUMERIC(5, 2)   NOT NULL DEFAULT 0,
    liquidity_score   NUMERIC(5, 2)   NOT NULL DEFAULT 0,
    spread_score      NUMERIC(5, 2)   NOT NULL DEFAULT 0,
    trader_score      NUMERIC(5, 2)   NOT NULL DEFAULT 0,
    trend_score       NUMERIC(5, 2)   NOT NULL DEFAULT 0,
    smart_money_ratio NUMERIC(5, 4)   NOT NULL DEFAULT 0,  -- 0.0 a 1.0
    reasoning         TEXT,
    generated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_bet_opportunities          PRIMARY KEY (id),
    CONSTRAINT fk_bet_opportunities_market   FOREIGN KEY (market_id)
                                                 REFERENCES markets(id),
    CONSTRAINT ck_bet_opportunities_side     CHECK (side IN ('YES', 'NO')),
    CONSTRAINT ck_bet_opportunities_score    CHECK (overall_score BETWEEN 0 AND 100),
    CONSTRAINT ck_bet_opportunities_ratio    CHECK (smart_money_ratio BETWEEN 0 AND 1)
);

CREATE INDEX idx_bet_opportunities_score      ON bet_opportunities (overall_score DESC);
CREATE INDEX idx_bet_opportunities_generated  ON bet_opportunities (generated_at DESC);
CREATE INDEX idx_bet_opportunities_market     ON bet_opportunities (market_id);

COMMENT ON TABLE  bet_opportunities               IS 'Oportunidades geradas pelo motor de análise';
COMMENT ON COLUMN bet_opportunities.overall_score IS 'Score ponderado de 0 a 100';
COMMENT ON COLUMN bet_opportunities.smart_money_ratio IS 'Proporção de top traders posicionados no mesmo lado';
