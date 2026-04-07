# PolyReader Backend

API REST para análise inteligente de apostas do Polymarket — identifica oportunidades com base no comportamento dos melhores traders.

## Stack

- **Java 21** (LTS) + **Spring Boot 3.3.5**
- **Spring Security 6** com JWT (Access Token 15min + Refresh Token 7d com Rotation)
- **Spring Data JPA** + **PostgreSQL 16**
- **Spring Cache** + **Redis 7**
- **Spring WebFlux WebClient** para consumo das APIs do Polymarket
- **Resilience4j** (Circuit Breaker + Retry por API)
- **Bucket4j** (Rate Limiting por IP)
- **Flyway 10** (migrações versionadas V1–V9)
- **ArchUnit** (testes de arquitetura)
- **Testcontainers** (testes de integração)

## Arquitetura

Clean Architecture estrita com 4 camadas:

```
com.polyreader/
├── domain/          # Entidades puras, ports (interfaces), exceções, value objects
│                    # Zero dependências de frameworks
├── application/     # Use cases, DTOs de request/response
│                    # Conhece apenas o domínio
├── infrastructure/  # JPA entities/repos/adapters, Spring Security, WebClients, Scheduler
│                    # Conhece application + domain
└── presentation/    # Controllers REST, Exception Handler
                     # Conhece apenas application
```

## Pré-requisitos

- **JDK 21** (Eclipse Temurin recomendado)
- **Docker + Docker Compose** (para PostgreSQL e Redis)
- **Maven 3.9+**

## Setup rápido

### 1. Clone e configure variáveis

```bash
git clone <url>
cd polybet/backend/polybet
cp .env.example .env
# Edite .env se necessário (padrões funcionam para dev)
```

### 2. Suba infraestrutura

```bash
docker compose up -d
# PostgreSQL na porta 5432, Redis na porta 6379
```

### 3. Execute a aplicação

```powershell
# Windows — necessário apontar para o JDK 21
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
mvn spring-boot:run
```

```bash
# Linux/Mac
JAVA_HOME=/usr/lib/jvm/java-21 mvn spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

Flyway executa as migrations automaticamente no startup.

### 4. Documentação da API

Acesse o Swagger UI: **http://localhost:8080/swagger-ui.html**

## Endpoints

### Autenticação (pública)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/auth/register` | Registrar nova conta |
| POST | `/api/v1/auth/login` | Login — retorna access + refresh token |
| POST | `/api/v1/auth/refresh` | Renovar tokens (Refresh Token Rotation) |
| POST | `/api/v1/auth/logout` | Revogar refresh token |

### Endpoints autenticados (requer `Authorization: Bearer {accessToken}`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/users/me` | Meu perfil |
| PATCH | `/api/v1/users/me` | Atualizar perfil |
| DELETE | `/api/v1/users/me` | Excluir conta (soft delete) |
| GET | `/api/v1/traders?limit=50` | Top traders por ROI |
| GET | `/api/v1/traders/{wallet}` | Detalhe de um trader |
| GET | `/api/v1/traders/{wallet}/positions` | Posições abertas de um trader |
| GET | `/api/v1/favorites` | Meus traders favoritos |
| POST | `/api/v1/favorites/{wallet}` | Adicionar aos favoritos |
| DELETE | `/api/v1/favorites/{wallet}` | Remover dos favoritos |
| GET | `/api/v1/markets?category=CRYPTO` | Mercados ativos (filtro por categoria) |
| GET | `/api/v1/markets/top?limit=20` | Top mercados por volume 24h |
| GET | `/api/v1/markets/{conditionId}` | Detalhe de um mercado |
| GET | `/api/v1/opportunities/best` | Melhores oportunidades de aposta |

### Parâmetros de `/api/v1/opportunities/best`

| Param | Tipo | Descrição |
|-------|------|-----------|
| `category` | enum | POLITICS, SPORTS, CRYPTO, ECONOMY, TECH, FINANCE, CLIMATE, CULTURE, OTHER |
| `minScore` | decimal | Score mínimo 0-100 (padrão: 40) |
| `side` | enum | YES ou NO |
| `minVolume` | decimal | Volume mínimo 24h em USD |
| `page` | int | Página (padrão: 0) |
| `size` | int | Itens por página (padrão: 20, máx: 50) |

## Motor de Análise (Score 0-100)

| Critério | Peso | Descrição |
|----------|------|-----------|
| Volume 24h | 25% | Alto volume = mais liquidez, menor slippage |
| Liquidez total | 20% | Profundidade do order book |
| Spread bid-ask | 20% | Spread estreito = custo menor de entrada/saída |
| SmartMoney | 25% | % dos top 50 traders posicionados nesse lado |
| Tendência | 10% | Variação de preço nas últimas 6h |

## Jobs Agendados

| Job | Frequência | Função |
|-----|-----------|--------|
| `syncLeaderboard` | 30min | Atualiza métricas dos top 100 traders |
| `syncMarkets` | 15min | Atualiza preços e dados dos mercados ativos |
| `syncPositions` | 20min | Atualiza posições abertas dos traders |
| `recordSnapshots` | 1h (hora em ponto) | Grava snapshots de preço (base do TrendScore) |
| `calculateOpportunities` | 20min | Recalcula scores e salva oportunidades |

## Variáveis de Ambiente

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/polyreader` | URL do banco |
| `DATABASE_USER` | `polyreader` | Usuário do banco |
| `DATABASE_PASSWORD` | `polyreader_dev` | Senha do banco |
| `REDIS_HOST` | `localhost` | Host do Redis |
| `REDIS_PORT` | `6379` | Porta do Redis |
| `JWT_SECRET` | *(dev only)* | Secret do JWT — **mude em produção** |
| `ALLOWED_ORIGINS` | `http://localhost:4200` | Origins permitidas no CORS |

## Testes

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"

# Testes unitários (rápido, sem banco)
mvn test -Dtest="UserTest,TraderPositionConfidenceLevelTest"

# Testes de arquitetura ArchUnit
mvn test -Dtest="ArchitectureTest"

# Todos os testes
mvn test
```

## Segurança

- **BCrypt strength 12** para senhas
- **Refresh Token Rotation**: token é invalidado após cada uso
- **Anti-timing attack**: o login sempre executa BCrypt (mesmo para emails inexistentes)
- **Rate Limiting**: 5 tentativas de login por IP por minuto (Bucket4j)
- **Security Headers**: CSP, HSTS, X-Frame-Options, X-Content-Type-Options
- **JWT Stateless**: sem sessão servidor — cada request é validado pelo token

## Estrutura do banco (Flyway)

```
V1 — users
V2 — refresh_tokens
V3 — traders
V4 — markets
V5 — trader_positions
V6 — user_favorite_traders
V7 — bet_opportunities
V8 — market_price_snapshots
V9 — índices compostos para performance
```
