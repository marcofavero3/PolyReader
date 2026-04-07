package com.polyreader;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ponto de entrada da aplicação PolyReader.
 *
 * <p>Anotações habilitadas nível raiz:
 * <ul>
 *   <li>{@code @SpringBootApplication} — autoconfigura beans, component scan e Boot</li>
 *   <li>{@code @EnableScheduling} — ativa o suporte a @Scheduled dos jobs de sync</li>
 *   <li>{@code @EnableCaching} — ativa a abstração de cache (@Cacheable / @CacheEvict)</li>
 * </ul>
 */
@SpringBootApplication
@EnableScheduling
@EnableCaching
public class PolyReaderApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolyReaderApplication.class, args);
    }
}
