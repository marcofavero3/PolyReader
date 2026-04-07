package com.polyreader.infrastructure.scheduler;

import com.polyreader.application.usecase.CalculateBetOpportunitiesUseCase;
import com.polyreader.infrastructure.polymarket.service.LeaderboardSyncService;
import com.polyreader.infrastructure.polymarket.service.MarketSyncService;
import com.polyreader.infrastructure.polymarket.service.PositionSyncService;
import com.polyreader.infrastructure.polymarket.service.PriceSnapshotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Scheduler central do PolyReader.
 *
 * <p>Coordena todos os jobs de sincronização e análise.
 * Cada job loga com um {@code jobId} único no MDC para rastreabilidade.
 *
 * <p><b>Ordem de execução importa:</b>
 * <ol>
 *   <li>{@code syncLeaderboard} — atualiza traders (base para tudo)</li>
 *   <li>{@code syncMarkets} — atualiza mercados com preços frescos</li>
 *   <li>{@code syncPositions} — atualiza posições (depende de traders + mercados)</li>
 *   <li>{@code recordSnapshots} — grava snapshots horários (depende de mercados)</li>
 *   <li>{@code calculateOpportunities} — calcula scores (depende de tudo acima)</li>
 * </ol>
 *
 * <p><b>fixedDelay vs cron:</b> Usamos {@code fixedDelay} para os jobs frequentes
 * — isso garante que o próximo ciclo só começa APÓS o anterior terminar,
 * evitando execuções sobrepostas em caso de lentidão da API externa.
 * O job de snapshots usa {@code cron} para disparar sempre na hora exata.
 */
@Component
public class SyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncScheduler.class);

    private final LeaderboardSyncService leaderboardSync;
    private final MarketSyncService marketSync;
    private final PositionSyncService positionSync;
    private final PriceSnapshotService snapshotService;
    private final CalculateBetOpportunitiesUseCase calculateOpportunities;

    public SyncScheduler(LeaderboardSyncService leaderboardSync,
                         MarketSyncService marketSync,
                         PositionSyncService positionSync,
                         PriceSnapshotService snapshotService,
                         CalculateBetOpportunitiesUseCase calculateOpportunities) {
        this.leaderboardSync = leaderboardSync;
        this.marketSync = marketSync;
        this.positionSync = positionSync;
        this.snapshotService = snapshotService;
        this.calculateOpportunities = calculateOpportunities;
    }

    /**
     * Sincroniza o leaderboard a cada 30 minutos.
     * Atualiza métricas (ROI, lucro, volume) dos top 100 traders.
     */
    @Scheduled(fixedDelay = 30 * 60 * 1000L, initialDelay = 60 * 1000L)
    public void syncLeaderboard() {
        runJob("sync-leaderboard", leaderboardSync::sync);
    }

    /**
     * Sincroniza mercados ativos a cada 15 minutos.
     * Atualiza preços, liquidez e spread de todos os mercados ativos.
     */
    @Scheduled(fixedDelay = 15 * 60 * 1000L, initialDelay = 2 * 60 * 1000L)
    public void syncMarkets() {
        runJob("sync-markets", marketSync::sync);
    }

    /**
     * Sincroniza posições dos traders a cada 20 minutos.
     * Depende de traders e mercados já sincronizados.
     */
    @Scheduled(fixedDelay = 20 * 60 * 1000L, initialDelay = 5 * 60 * 1000L)
    public void syncPositions() {
        runJob("sync-positions", positionSync::sync);
    }

    /**
     * Grava snapshots de preço todo hora em ponto.
     * Alimenta o TrendScore no motor de scoring.
     */
    @Scheduled(cron = "0 0 * * * *")
    public void recordPriceSnapshots() {
        runJob("record-snapshots", snapshotService::recordSnapshots);
    }

    /**
     * Recalcula oportunidades a cada 20 minutos.
     * Executa após os jobs de mercados e posições para ter dados frescos.
     * initialDelay de 10min garante que os outros jobs já rodaram.
     */
    @Scheduled(fixedDelay = 20 * 60 * 1000L, initialDelay = 10 * 60 * 1000L)
    public void calculateOpportunities() {
        runJob("calculate-opportunities", calculateOpportunities::execute);
    }

    /**
     * Helper que envolve cada job com logging estruturado e MDC.
     */
    private void runJob(String jobName, Runnable job) {
        String jobId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("jobId", jobId);
        MDC.put("jobName", jobName);
        Instant start = Instant.now();

        try {
            log.info("[JOB START] {} (id={})", jobName, jobId);
            job.run();
            long durationMs = Instant.now().toEpochMilli() - start.toEpochMilli();
            log.info("[JOB OK] {} completado em {}ms", jobName, durationMs);
        } catch (Exception e) {
            long durationMs = Instant.now().toEpochMilli() - start.toEpochMilli();
            log.error("[JOB FAIL] {} falhou após {}ms: {}", jobName, durationMs, e.getMessage(), e);
        } finally {
            MDC.remove("jobId");
            MDC.remove("jobName");
        }
    }
}
