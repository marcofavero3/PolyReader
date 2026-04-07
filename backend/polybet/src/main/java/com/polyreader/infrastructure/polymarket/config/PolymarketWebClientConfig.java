package com.polyreader.infrastructure.polymarket.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Configuração dos 3 WebClients para as APIs do Polymarket.
 *
 * <p><b>Decisão de design — Por que 3 WebClients separados?</b>
 * Cada API tem uma base URL diferente, e o WebClient é configurado
 * por base URL. Criar 3 beans nomeados (@Qualifier) permite:
 * <ul>
 *   <li>Monitoramento independente por circuit breaker</li>
 *   <li>Timeouts configurados individualmente por API</li>
 *   <li>Facilitar substituição de uma API sem afetar as outras</li>
 * </ul>
 *
 * <p><b>Retry automático:</b> 3 tentativas com backoff exponencial (1s, 2s, 4s)
 * em qualquer erro 5xx ou de conexão. Erros 4xx NÃO são retentados
 * (BadRequest, NotFound são erros permanentes).
 *
 * <p><b>Timeouts:</b>
 * <ul>
 *   <li>Connect timeout: 5s — tempo para estabelecer a conexão TCP</li>
 *   <li>Read timeout: 10s — tempo máximo aguardando resposta</li>
 * </ul>
 */
@Configuration
public class PolymarketWebClientConfig {

    private static final Logger log = LoggerFactory.getLogger(PolymarketWebClientConfig.class);

    @Value("${polymarket.gamma-api-url}")
    private String gammaApiUrl;

    @Value("${polymarket.data-api-url}")
    private String dataApiUrl;

    @Value("${polymarket.clob-api-url}")
    private String clobApiUrl;

    @Value("${polymarket.timeout.connect:5000}")
    private int connectTimeoutMs;

    @Value("${polymarket.timeout.read:10000}")
    private int readTimeoutMs;

    @Value("${polymarket.retry.max-attempts:3}")
    private int maxRetryAttempts;

    @Value("${polymarket.retry.initial-interval:1000}")
    private long retryInitialIntervalMs;

    // ── Beans dos WebClients ──────────────────────────────────────────────────

    @Bean("gammaWebClient")
    public WebClient gammaWebClient() {
        return buildWebClient(gammaApiUrl, "gamma");
    }

    @Bean("dataWebClient")
    public WebClient dataWebClient() {
        return buildWebClient(dataApiUrl, "data");
    }

    @Bean("clobWebClient")
    public WebClient clobWebClient() {
        return buildWebClient(clobApiUrl, "clob");
    }

    // ── Factory method privada ────────────────────────────────────────────────

    /**
     * Constrói um WebClient com:
     * <ul>
     *   <li>HttpClient Netty com timeouts configurados</li>
     *   <li>Filtro de retry com backoff exponencial</li>
     *   <li>Filtro de logging de requests/responses em DEBUG</li>
     *   <li>Header Accept: application/json padrão</li>
     * </ul>
     */
    private WebClient buildWebClient(String baseUrl, String clientName) {
        HttpClient httpClient = HttpClient.create()
                // Timeout para estabelecer conexão TCP
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMs)
                // Timeout para leitura da resposta
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(readTimeoutMs, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(connectTimeoutMs, TimeUnit.MILLISECONDS))
                )
                // Retry com backoff exponencial para erros transitórios
                .responseTimeout(Duration.ofMillis(readTimeoutMs));

        return WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                // Filtro de retry: 3 tentativas com backoff exponencial
                .filter(retryFilter(clientName))
                // Filtro de logging para debug
                .filter(loggingFilter(clientName))
                .build();
    }

    /**
     * Filtro de retry com backoff exponencial.
     *
     * <p>Retenta apenas em erros de servidor (5xx) e de I/O.
     * Erros 4xx (Bad Request, Not Found) NÃO são retentados.
     */
    private ExchangeFilterFunction retryFilter(String clientName) {
        return (request, next) -> next.exchange(request)
                .flatMap(response -> {
                    if (response.statusCode().is5xxServerError()) {
                        return Mono.error(new RuntimeException(
                                clientName + " API retornou " + response.statusCode()
                        ));
                    }
                    return Mono.just(response);
                })
                .retryWhen(Retry.backoff(maxRetryAttempts, Duration.ofMillis(retryInitialIntervalMs))
                        .jitter(0.1) // 10% de jitter para evitar thundering herd
                        .doBeforeRetry(signal ->
                                log.warn("[{}] Tentativa {} de {} — erro: {}",
                                        clientName,
                                        signal.totalRetries() + 1,
                                        maxRetryAttempts,
                                        signal.failure().getMessage())
                        )
                );
    }

    /**
     * Filtro de logging: loga URL e status HTTP em nível DEBUG.
     * Não loga bodies para evitar logs muito verbosos.
     */
    private ExchangeFilterFunction loggingFilter(String clientName) {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            log.debug("[{}] → {} {}", clientName, request.method(), request.url());
            return Mono.just(request);
        });
    }
}
