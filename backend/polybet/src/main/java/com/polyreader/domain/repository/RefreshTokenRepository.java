package com.polyreader.domain.repository;

import java.util.Optional;

/**
 * Port de repositório para Refresh Tokens.
 *
 * <p>Os refresh tokens são armazenados com hash bcrypt no banco,
 * então a busca é feita pelo token hash, não pelo token bruto.
 *
 * <p><b>Refresh Token Rotation:</b> A cada uso, o token é invalidado
 * e um novo par é gerado. Isso é implementado na camada application
 * usando este port.
 */
public interface RefreshTokenRepository {

    /**
     * Persiste o hash do refresh token.
     *
     * @param tokenHash  hash bcrypt do token
     * @param userId     ID do usuário dono do token
     * @param expiresAt  timestamp de expiração em segundos epoch
     */
    void save(String tokenHash, String userId, long expiresAt);

    /**
     * Busca o userId associado a um hash de token, se ainda válido.
     *
     * @param tokenHash  hash bcrypt a buscar
     * @return userId se encontrado e não expirado/revogado
     */
    Optional<String> findUserIdByTokenHash(String tokenHash);

    /**
     * Revoga um token específico (logout ou após rotação).
     */
    void revokeByTokenHash(String tokenHash);

    /**
     * Revoga todos os tokens de um usuário (logout global).
     */
    void revokeAllByUserId(String userId);
}
