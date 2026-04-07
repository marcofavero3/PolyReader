package com.polyreader.infrastructure.persistence.repository;

import com.polyreader.infrastructure.persistence.entity.TraderJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository para {@link TraderJpaEntity}.
 */
@Repository
public interface TraderJpaRepository extends JpaRepository<TraderJpaEntity, UUID> {

    Optional<TraderJpaEntity> findByWalletAddress(String walletAddress);

    boolean existsByWalletAddress(String walletAddress);

    List<TraderJpaEntity> findByActiveTrue();

    @Query("SELECT t FROM TraderJpaEntity t WHERE t.active = true ORDER BY t.realRoi DESC")
    List<TraderJpaEntity> findTopByRealRoiDesc(Pageable pageable);
}
