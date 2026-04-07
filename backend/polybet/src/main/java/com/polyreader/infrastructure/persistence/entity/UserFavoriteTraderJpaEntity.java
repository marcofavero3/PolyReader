package com.polyreader.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_favorite_traders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFavoriteTraderJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "trader_id", nullable = false)
    private UUID traderId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
