package com.polyreader.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração da documentação OpenAPI 3.0 via SpringDoc.
 *
 * <p>Acesse em: <a href="http://localhost:8080/swagger-ui.html">swagger-ui.html</a>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI polyReaderOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PolyReader API")
                        .description("""
                                API de análise de apostas inteligentes do Polymarket.
                                
                                ## Fluxo de autenticação
                                1. **POST /api/v1/auth/register** — Crie sua conta
                                2. **POST /api/v1/auth/login** — Obtenha access + refresh token
                                3. Use o `accessToken` no header: `Authorization: Bearer {accessToken}`
                                4. **POST /api/v1/auth/refresh** — Renove o access token quando expirar (15min)
                                
                                ## Motor de Análise (Score 0-100)
                                | Critério | Peso | Descrição |
                                |---|---|---|
                                | Volume 24h | 25% | Liquidez de negociação |
                                | Liquidez total | 20% | Profundidade do order book |
                                | Spread bid-ask | 20% | Custo de entrada/saída |
                                | Smart Money | 25% | % dos top traders posicionados |
                                | Tendência | 10% | Variação de preço nas últimas 6h |
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("PolyReader")
                                .url("https://github.com/polyreader"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Desenvolvimento"),
                        new Server().url("https://api.polyreader.app").description("Produção")
                ))
                // Adiciona o esquema de segurança Bearer JWT globalmente
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .name("bearerAuth")
                                        .description("Informe o JWT access token obtido no login")
                        )
                );
    }
}
