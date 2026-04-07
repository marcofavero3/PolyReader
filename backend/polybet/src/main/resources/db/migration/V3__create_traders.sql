-- ============================================================
-- V3: Criação da tabela traders
-- ============================================================

CREATE TABLE traders (
    id              UUID            NOT NULL,
    wallet_address  VARCHAR(42)     NOT NULL,  -- Endereço Ethereum: 0x + 40 hex chars
    display_name    VARCHAR(100),
    total_profit    NUMERIC(20, 2)  NOT NULL DEFAULT 0,
    real_roi        NUMERIC(10, 6)  NOT NULL DEFAULT 0,  -- Ex: 1.234567 = 123.4567%
    total_volume    NUMERIC(20, 2)  NOT NULL DEFAULT 0,
    total_trades    INTEGER         NOT NULL DEFAULT 0,
    last_synced_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    active          BOOLEAN         NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_traders                PRIMARY KEY (id),
    CONSTRAINT uq_traders_wallet_address UNIQUE (wallet_address)
);

CREATE INDEX idx_traders_wallet_address ON traders (wallet_address);
CREATE INDEX idx_traders_roi_desc       ON traders (real_roi DESC) WHERE active = TRUE;
CREATE INDEX idx_traders_profit_desc    ON traders (total_profit DESC) WHERE active = TRUE;

COMMENT ON TABLE  traders               IS 'Traders do Polymarket monitorados pelo sistema';
COMMENT ON COLUMN traders.wallet_address IS 'Endereço Ethereum do trader (identificador on-chain)';
COMMENT ON COLUMN traders.real_roi       IS 'ROI calculado com custo real de entrada (inclui fees)';
