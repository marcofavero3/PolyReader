package com.polyreader.infrastructure.security.jwt;

import com.polyreader.domain.entity.User;
import com.polyreader.domain.exception.TokenExpiredException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * Serviço de geração e validação de JWTs.
 *
 * <p>Usa JJWT 0.12.x com API fluente. A chave é derivada do secret configurado
 * no application.yml. O secret deve ter no mínimo 256 bits (32 chars) para
 * garantir segurança do HMAC-SHA256.
 *
 * <p><b>Claims do access token:</b>
 * <ul>
 *   <li>{@code sub} — userId (UUID como string)</li>
 *   <li>{@code email} — e-mail do usuário</li>
 *   <li>{@code role} — papel (USER/ADMIN)</li>
 *   <li>{@code iat} — issued at (UTC)</li>
 *   <li>{@code exp} — expira em (UTC)</li>
 * </ul>
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final SecretKey signingKey;
    private final long accessTokenExpirySeconds;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.access-token-expiry}") long accessTokenExpirySeconds) {
        // Keys.hmacShaKeyFor garante que a chave tem tamanho adequado para HS256
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirySeconds = accessTokenExpirySeconds;
    }

    /**
     * Gera um access token JWT assinado com as claims do usuário.
     */
    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(accessTokenExpirySeconds);

        return Jwts.builder()
                .subject(user.getId().toString())
                .claims(Map.of(
                        "email", user.getEmail(),
                        "role", user.getRole().name()
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Extrai e valida o token JWT, retornando as claims.
     *
     * @throws TokenExpiredException se o token expirou
     * @throws JwtException          se o token for inválido/adulterado
     */
    public Claims validateAndExtractClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException ex) {
            log.debug("JWT expirado: {}", ex.getMessage());
            throw new TokenExpiredException();
        } catch (JwtException ex) {
            log.warn("JWT inválido: {}", ex.getMessage());
            throw ex;
        }
    }

    /**
     * Extrai o userId (subject) do token sem validar expiração.
     * Útil para logging mesmo após expiração.
     */
    public String extractUserId(String token) {
        return validateAndExtractClaims(token).getSubject();
    }

    public long getAccessTokenExpirySeconds() {
        return accessTokenExpirySeconds;
    }
}
