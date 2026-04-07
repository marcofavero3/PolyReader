-- ============================================================
-- V9: Índices adicionais para performance
-- ============================================================
-- Complementa os índices básicos criados nas migrations anteriores
-- com índices compostos para queries mais complexas.

-- Busca de oportunidades com filtro por categoria (JOIN markets)
CREATE INDEX idx_bet_opps_market_score
    ON bet_opportunities (market_id, overall_score DESC);

-- Busca de posições abertas por mercado + lado (SmartMoneyScore)
CREATE INDEX idx_positions_market_side_open
    ON trader_positions (market_id, side, open)
    WHERE open = TRUE;

-- Busca de traders favoritos com posições abertas (endpoint /favorites)
CREATE INDEX idx_user_favs_trader_user
    ON user_favorite_traders (trader_id, user_id);

-- Consulta de mercados ativos por volume para snapshot job
CREATE INDEX idx_markets_active_volume
    ON markets (active, volume_24h DESC)
    WHERE active = TRUE AND resolved = FALSE;

-- Limpeza de oportunidades antigas (manter 500 mais recentes)
-- A query usa: DELETE FROM bet_opportunities WHERE id NOT IN (SELECT id ... ORDER BY generated_at DESC LIMIT 500)
-- O índice já existe em generated_at DESC (V7)

COMMENT ON INDEX idx_bet_opps_market_score     IS 'Join de oportunidades com filtro por categoria';
COMMENT ON INDEX idx_positions_market_side_open IS 'SmartMoneyScore: traders posicionados por lado';
COMMENT ON INDEX idx_markets_active_volume      IS 'Job de snapshots: top N mercados por volume';
