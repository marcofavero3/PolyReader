package com.polyreader.infrastructure.security.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Filtro de Rate Limiting para o endpoint de login.
 *
 * <p>Limita 5 tentativas por IP por minuto usando Bucket4j (token bucket algorithm).
 * Após exceder, retorna 429 Too Many Requests com mensagem JSON padrão.
 *
 * <p><b>Por que não usar Redis aqui?</b> Para simplicidade na Fase 1, os buckets
 * são mantidos em memória com {@link ConcurrentHashMap}. Em produção multi-instância,
 * migrar para Bucket4j + Redis Distributed Cache (Fase 5).
 *
 * <p><b>Isolamento:</b> O filtro só atua no path {@code /api/v1/auth/login}.
 * Outros endpoints não são afetados.
 */
@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final int MAX_REQUESTS_PER_MINUTE = 5;

    // Mapa IP → Bucket (substituir por Redis em produção multi-instância)
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        if (!LOGIN_PATH.equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = extractClientIp(request);
        Bucket bucket = buckets.computeIfAbsent(clientIp, this::createBucket);

        if (!bucket.tryConsume(1)) {
            // 429 com corpo JSON padronizado
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("""
                    {
                      "status": 429,
                      "error": "Too Many Requests",
                      "message": "Muitas tentativas de login. Aguarde 1 minuto e tente novamente."
                    }
                    """);
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Cria um bucket com capacidade de 5 tokens que se reabastece a cada minuto.
     */
    private Bucket createBucket(String ip) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(MAX_REQUESTS_PER_MINUTE)
                .refillGreedy(MAX_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    /**
     * Extrai o IP real do cliente, considerando proxies reversos (X-Forwarded-For).
     */
    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
