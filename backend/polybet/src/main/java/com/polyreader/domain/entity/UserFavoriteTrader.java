package com.polyreader.domain.entity;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio {@code UserFavoriteTrader}.
 *
 * <p>Representa a associação entre um {@link User} e um {@link Trader} favorito.
 * Por ser uma entidade de domínio simples (sem lógica de negócio complexa),
 * ela serve principalmente como agregador para a camada de presentation
 * exibir as posições abertas dos traders favoritos do usuário.
 */
public class UserFavoriteTrader {

    private UUID id;
    private User user;
    private Trader trader;
    private Instant createdAt;

    public UserFavoriteTrader(UUID id, User user, Trader trader, Instant createdAt) {
        this.id = id;
        this.user = user;
        this.trader = trader;
        this.createdAt = createdAt;
    }

    public static UserFavoriteTrader create(User user, Trader trader) {
        return new UserFavoriteTrader(UUID.randomUUID(), user, trader, Instant.now());
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public Trader getTrader() { return trader; }
    public Instant getCreatedAt() { return createdAt; }
}
