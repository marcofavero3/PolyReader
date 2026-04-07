package com.polyreader.unit.domain;

import com.polyreader.domain.entity.TraderPosition;
import com.polyreader.domain.entity.Trader;
import com.polyreader.domain.entity.Market;
import com.polyreader.domain.valueobject.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Testes unitários para a lógica de {@link ConfidenceLevel} em {@link TraderPosition}.
 *
 * <p>Esta é a regra de negócio mais crítica deste domínio:
 * o quanto um trader está "apostando forte" comparado ao seu histórico.
 */
@DisplayName("TraderPosition ConfidenceLevel Tests")
class TraderPositionConfidenceLevelTest {

    private final Trader trader = makeDummyTrader();
    private final Market market = makeDummyMarket();

    @ParameterizedTest(name = "invested={0}, avg={1} → expected={2}")
    @CsvSource({
            "2001, 1000, HIGH",   // > 2x estrito → HIGH
            "2000, 1000, MEDIUM", // = 2x exato → MEDIUM (> 2x, não >=)
            "1999, 1000, MEDIUM", // < 2x mas > 0.8x → MEDIUM
            "800,  1000, MEDIUM", // = 0.8x → MEDIUM
            "799,  1000, LOW",    // < 0.8x → LOW
            "0,    1000, LOW",    // 0 investido → LOW
    })
    @DisplayName("ConfidenceLevel deve ser calculado corretamente")
    void confidenceLevel_shouldBeCalculatedCorrectly(int invested, int avg, String expected) {
        TraderPosition position = TraderPosition.create(
                trader, market, Side.YES,
                BigDecimal.valueOf(0.6),
                BigDecimal.valueOf(0.65),
                BigDecimal.valueOf(invested),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.valueOf(avg)
        );

        assertThat(position.getConfidenceLevel().name()).isEqualTo(expected);
    }

    @Test
    @DisplayName("ConfidenceLevel deve ser MEDIUM quando avg é zero (sem histórico)")
    void confidenceLevel_shouldBeMediumWhenAvgIsZero() {
        TraderPosition position = TraderPosition.create(
                trader, market, Side.NO,
                BigDecimal.valueOf(0.3),
                BigDecimal.valueOf(0.25),
                BigDecimal.valueOf(5000),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );

        assertThat(position.getConfidenceLevel()).isEqualTo(ConfidenceLevel.MEDIUM);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Trader makeDummyTrader() {
        return Trader.create(
                "0xabcdef1234567890", "TraderX",
                BigDecimal.valueOf(100000), BigDecimal.valueOf(2.5),
                BigDecimal.valueOf(500000), 150
        );
    }

    private Market makeDummyMarket() {
        return Market.create(
                "condition-id-test", "Will X happen?",
                MarketCategory.POLITICS,
                BigDecimal.valueOf(0.65), BigDecimal.valueOf(0.35),
                BigDecimal.valueOf(200000), BigDecimal.valueOf(1000000),
                BigDecimal.valueOf(0.01),
                Instant.now().plusSeconds(86400)
        );
    }
}
