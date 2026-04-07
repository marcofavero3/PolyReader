package com.polyreader.application.usecase;

import com.polyreader.application.dto.request.RegisterRequest;
import com.polyreader.application.dto.response.AuthResponse;
import com.polyreader.domain.entity.User;
import com.polyreader.domain.exception.UserAlreadyExistsException;
import com.polyreader.domain.repository.UserRepository;
import com.polyreader.infrastructure.security.jwt.JwtService;
import com.polyreader.infrastructure.security.jwt.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso: Registrar novo usuário.
 *
 * <p><b>Responsabilidade:</b> Orquestra a criação de um novo usuário,
 * garantindo unicidade do e-mail e gerando os tokens JWT iniciais
 * para que o usuário já possa usar a API imediatamente após o registro.
 *
 * <p><b>Por que na camada application?</b> Este use case coordena
 * múltiplos serviços de infraestrutura (encoder, JWT, repositório) e
 * contém a lógica de orquestração — nem domínio puro nem controller.
 *
 * <p><b>Fluxo:</b>
 * <ol>
 *   <li>Valida unicidade do e-mail</li>
 *   <li>Codifica a senha com BCrypt</li>
 *   <li>Cria a entidade User via factory method do domínio</li>
 *   <li>Persiste o User</li>
 *   <li>Gera access token + refresh token</li>
 *   <li>Retorna AuthResponse com os tokens</li>
 * </ol>
 */
@Service
public class RegisterUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegisterUseCase.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    // Injeção via construtor — NUNCA via @Autowired em campo
    public RegisterUseCase(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResponse execute(RegisterRequest request) {
        log.info("Tentativa de registro para e-mail: {}", request.email());

        // Regra: e-mail deve ser único no sistema
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException(request.email());
        }

        // BCrypt com strength 12 — configurado no SecurityConfig
        String passwordHash = passwordEncoder.encode(request.password());

        // Factory method do domínio: gera UUID, timestamps e role padrão
        User user = User.create(request.email(), passwordHash, request.displayName());

        User saved = userRepository.save(user);

        log.info("Usuário registrado com sucesso: id={}, email={}", saved.getId(), saved.getEmail());

        // Gera tokens JWT imediatamente após registro
        String accessToken = jwtService.generateAccessToken(saved);
        String refreshToken = refreshTokenService.createRefreshToken(saved.getId().toString());

        return new AuthResponse(
                saved.getId().toString(),
                saved.getEmail(),
                saved.getDisplayName(),
                accessToken,
                refreshToken,
                jwtService.getAccessTokenExpirySeconds()
        );
    }
}
