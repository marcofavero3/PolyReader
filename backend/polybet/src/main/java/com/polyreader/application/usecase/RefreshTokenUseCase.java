package com.polyreader.application.usecase;

import com.polyreader.application.dto.request.RefreshTokenRequest;
import com.polyreader.application.dto.response.TokenResponse;
import com.polyreader.domain.entity.User;
import com.polyreader.domain.exception.ResourceNotFoundException;
import com.polyreader.domain.exception.TokenRevokedException;
import com.polyreader.domain.repository.UserRepository;
import com.polyreader.infrastructure.security.jwt.JwtService;
import com.polyreader.infrastructure.security.jwt.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Caso de uso: Renovar tokens via Refresh Token Rotation.
 *
 * <p><b>Refresh Token Rotation:</b> A cada chamada ao /refresh:
 * <ol>
 *   <li>O refresh token atual é validado e revogado imediatamente</li>
 *   <li>Um novo par access + refresh é gerado</li>
 *   <li>Se o mesmo refresh token for usado duas vezes, o segundo uso falha</li>
 * </ol>
 *
 * <p>Isso protege contra roubo de refresh tokens: se um atacante roubar
 * e usar o token, o usuário legítimo terá seu token mais novo rejeitado,
 * alertando sobre o comprometimento.
 */
@Service
public class RefreshTokenUseCase {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenUseCase.class);

    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public RefreshTokenUseCase(RefreshTokenService refreshTokenService,
                               UserRepository userRepository,
                               JwtService jwtService) {
        this.refreshTokenService = refreshTokenService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public TokenResponse execute(RefreshTokenRequest request) {
        String rawToken = request.refreshToken();

        // Valida o token e obtém o userId — lança TokenRevokedException se inválido
        String userId = refreshTokenService.validateAndGetUserId(rawToken);

        // Revoga o token usado (Rotation) — próximo uso do mesmo token falhará
        refreshTokenService.revokeToken(rawToken);

        // Busca o usuário para garantir que ainda existe e está ativo
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", userId));

        if (!user.isActive()) {
            throw new TokenRevokedException();
        }

        log.info("Refresh Token Rotation para userId={}", userId);

        // Gera novo par de tokens
        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = refreshTokenService.createRefreshToken(userId);

        return new TokenResponse(
                newAccessToken,
                newRefreshToken,
                jwtService.getAccessTokenExpirySeconds()
        );
    }
}
