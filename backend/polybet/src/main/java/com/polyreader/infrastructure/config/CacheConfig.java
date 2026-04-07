package com.polyreader.infrastructure.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;

/**
 * Configuração do cache Redis com TTLs específicos por cache.
 *
 * <p><b>Estratégia de TTL:</b>
 * <ul>
 *   <li>{@code markets} — 5 minutos: sincronizados a cada 15min, TTL garante freshness</li>
 *   <li>{@code market} — 5 minutos: detalhe de mercado individual</li>
 *   <li>{@code markets-top} — 5 minutos: top por volume</li>
 *   <li>{@code opportunities} — 5 minutos: recalculadas a cada 20min</li>
 * </ul>
 *
 * <p>A serialização usa Jackson JSON para que os dados sejam legíveis
 * no Redis (facilita debug via redis-cli).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    private static final Duration DEFAULT_TTL = Duration.ofMinutes(5);

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(DEFAULT_TTL)
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> cacheConfigs = Map.of(
                "markets",       defaultConfig.entryTtl(Duration.ofMinutes(5)),
                "market",        defaultConfig.entryTtl(Duration.ofMinutes(5)),
                "markets-top",   defaultConfig.entryTtl(Duration.ofMinutes(5)),
                "opportunities", defaultConfig.entryTtl(Duration.ofMinutes(5))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}
