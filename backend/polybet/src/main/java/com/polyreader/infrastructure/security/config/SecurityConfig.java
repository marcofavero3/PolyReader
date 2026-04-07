package com.polyreader.infrastructure.security.config;

import com.polyreader.infrastructure.security.filter.JwtAuthenticationFilter;
import com.polyreader.infrastructure.security.filter.RateLimitingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuração central do Spring Security 6.x.
 *
 * <p><b>Decisões de design:</b>
 * <ul>
 *   <li>Stateless: sem sessão HTTP — apenas JWT para autenticação</li>
 *   <li>CSRF desabilitado: correto para APIs REST stateless com JWT</li>
 *   <li>CORS configurado via application.yml para fácil ajuste por ambiente</li>
 *   <li>BCrypt strength 12 para senhas de usuário</li>
 *   <li>Headers de segurança HTTP explicitamente configurados</li>
 * </ul>
 *
 * <p><b>Ordem dos filtros customizados:</b>
 * <pre>
 *   RateLimitingFilter → JwtAuthenticationFilter → [Spring Security chain]
 * </pre>
 * O rate limiting deve vir antes do JWT para bloquear IPs abusivos
 * antes de qualquer processamento criptográfico.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitingFilter rateLimitingFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          RateLimitingFilter rateLimitingFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.rateLimitingFilter = rateLimitingFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // ── Desabilitar CSRF: APIs REST com JWT são stateless ──────────
                .csrf(AbstractHttpConfigurer::disable)

                // ── CORS ────────────────────────────────────────────────────────
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // ── Sessão: STATELESS — JWT cuida da autenticação ───────────────
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ── Regras de autorização ──────────────────────────────────────
                .authorizeHttpRequests(auth -> auth
                        // Endpoints públicos
                        .requestMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/actuator/health"
                        ).permitAll()
                        // Swagger UI público em dev
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()
                        // Tudo mais requer autenticação
                        .anyRequest().authenticated()
                )

                // ── Headers de segurança HTTP ─────────────────────────────────
                .headers(headers -> headers
                        // X-Content-Type-Options: nosniff
                        .contentTypeOptions(contentType -> {})
                        // X-Frame-Options: DENY
                        .frameOptions(frame -> frame.deny())
                        // Strict-Transport-Security (HSTS)
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000) // 1 ano
                        )
                        // Content-Security-Policy
                        .contentSecurityPolicy(csp ->
                                csp.policyDirectives(
                                        "default-src 'self'; " +
                                        "frame-ancestors 'none'; " +
                                        "script-src 'self'"
                                )
                        )
                        // Referrer-Policy
                        .referrerPolicy(referrer ->
                                referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                        )
                )

                // ── Filtros customizados ───────────────────────────────────────
                .addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    /**
     * Configura CORS com as origins permitidas vindas do application.yml.
     * Suporta múltiplas origins separadas por vírgula.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Parse múltiplas origins separadas por vírgula
        List<String> origins = List.of(allowedOrigins.split(","));
        config.setAllowedOrigins(origins.stream().map(String::trim).toList());

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // Cache do preflight por 1 hora

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    /**
     * BCryptPasswordEncoder com strength 12 para senhas de usuário.
     *
     * <p>Strength 12 ≈ 250ms no hardware moderno — adequado para login/registro.
     * Força bruta offline com 10^9 tentativas/s levaria > 1000 anos para crackear
     * uma senha aleatória de 8 chars com maiúscula e número.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
