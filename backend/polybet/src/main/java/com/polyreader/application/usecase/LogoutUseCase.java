package com.polyreader.application.usecase;

import com.polyreader.application.dto.request.LogoutRequest;
import com.polyreader.infrastructure.security.jwt.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: Logout do usuário.
 *
 * <p>Revoga o refresh token específico no banco, mas mantém o access token
 * válido até expirar (15 min). Em produção, isso é aceitável — o access token
 * tem vida curta o suficiente para que o risco seja mínimo.
 *
 * <p>Para invalidação imediata de access tokens, seria necessário manter
 * uma blocklist no Redis — funcionalidade que pode ser adicionada na Fase 5.
 */
@Service
public class LogoutUseCase {

    private static final Logger log = LoggerFactory.getLogger(LogoutUseCase.class);

    private final RefreshTokenService refreshTokenService;

    public LogoutUseCase(RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public void execute(LogoutRequest request, String userId) {
        log.info("Logout para userId={}", userId);
        refreshTokenService.revokeToken(request.refreshToken());
    }
}
