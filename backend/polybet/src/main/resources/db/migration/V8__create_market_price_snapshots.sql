-- ============================================================
-- V8: Criação da tabela market_price_snapshots
-- ============================================================

CREATE TABLE market_price_snapshots (
    id           UUID            NOT NULL,
    market_id    UUID            NOT NULL,
    price_yes    NUMERIC(10, 6)  NOT NULL,
    price_no     NUMERIC(10, 6)  NOT NULL,
    volume       NUMERIC(20, 2)  NOT NULL,
    recorded_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_market_price_snapshots        PRIMARY KEY (id),
    CONSTRAINT fk_market_price_snapshots_market FOREIGN KEY (market_id)
                                                    REFERENCES markets(id)
                                                    ON DELETE CASCADE
);

-- Índice composto para a query TrendScore: busca snapshot mais próximo de 6h atrás
CREATE INDEX idx_snapshots_market_recorded ON market_price_snapshots (market_id, recorded_at DESC);

-- Índice para limpeza de snapshots antigos (manter apenas os últimos N dias)
CREATE INDEX idx_snapshots_recorded_at ON market_price_snapshots (recorded_at DESC);

COMMENT ON TABLE  market_price_snapshots IS 'Histórico de preços de mercados — gravado a cada hora';
COMMENT ON COLUMN market_price_snapshots.price_yes IS 'Probabilidade YES no momento do snapshot (0.0 a 1.0)';
