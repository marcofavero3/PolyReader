package com.polyreader.application.usecase;

import com.polyreader.application.dto.request.LoginRequest;
import com.polyreader.application.dto.response.AuthResponse;
import com.polyreader.domain.entity.User;
import com.polyreader.domain.exception.InvalidCredentialsException;
import com.polyreader.domain.repository.UserRepository;
import com.polyreader.infrastructure.security.jwt.JwtService;
import com.polyreader.infrastructure.security.jwt.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: Login de usuário existente.
 *
 * <p><b>Segurança anti-timing attack:</b> O método sempre executa o
 * {@code passwordEncoder.matches()} mesmo quando o usuário não existe,
 * evitando que um atacante descubra e-mails válidos medindo o tempo de resposta.
 *
 * <p><b>Fluxo:</b>
 * <ol>
 *   <li>Busca o usuário por e-mail (retorna Optional)</li>
 *   <li>Verifica senha — se usuário não existe, compara com hash dummy</li>
 *   <li>Verifica se o usuário está ativo (não foi soft-deleted)</li>
 *   <li>Gera novo par de tokens (access + refresh)</li>
 * </ol>
 */
@Service
public class LoginUseCase {

    private static final Logger log = LoggerFactory.getLogger(LoginUseCase.class);

    // Hash dummy para evitar timing attack — BCrypt de "dummypassword"
    private static final String DUMMY_HASH =
            "$2a$12$RGDNecoUvS6H7GMnGLHZ8.6P6gI3i/x3.1sn4NqtGsLiP6KtBH8Iy";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public LoginUseCase(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService,
                        RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResponse execute(LoginRequest request) {
        log.info("Tentativa de login para e-mail: {}", request.email());

        var userOpt = userRepository.findByEmail(request.email());

        // Anti-timing attack: sempre executa BCrypt mesmo se usuário não existe
        String hashToCheck = userOpt.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean passwordValid = passwordEncoder.matches(request.password(), hashToCheck);

        if (userOpt.isEmpty() || !passwordValid) {
            log.warn("Login falhou para e-mail: {} — credenciais inválidas", request.email());
            throw new InvalidCredentialsException();
        }

        User user = userOpt.get();

        if (!user.isActive()) {
            log.warn("Login falhou para e-mail: {} — conta desativada", request.email());
            throw new InvalidCredentialsException();
        }

        log.info("Login bem-sucedido: userId={}", user.getId());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user.getId().toString());

        return new AuthResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getDisplayName(),
                accessToken,
                refreshToken,
                jwtService.getAccessTokenExpirySeconds()
        );
    }
}
