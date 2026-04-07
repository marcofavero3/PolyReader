package com.polyreader.infrastructure.security.filter;

import com.polyreader.domain.exception.TokenExpiredException;
import com.polyreader.infrastructure.security.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro de autenticação JWT que roda uma vez por requisição.
 *
 * <p><b>Fluxo:</b>
 * <ol>
 *   <li>Extrai o token do header {@code Authorization: Bearer <token>}</li>
 *   <li>Valida e extrai as claims usando {@link JwtService}</li>
 *   <li>Popula o {@code SecurityContextHolder} com a autenticação</li>
 *   <li>Passa a requisição ao próximo filtro</li>
 * </ol>
 *
 * <p>Se o token for inválido ou ausente, a requisição continua sem autenticação.
 * O Spring Security protegerá endpoints protegidos com 401 automaticamente.
 *
 * <p><b>Por que estende {@link OncePerRequestFilter}?</b> Garante que o filtro
 * execute exatamente uma vez por requisição, mesmo em chains com forward/include.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTH_HEADER = "Authorization";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims claims = jwtService.validateAndExtractClaims(token);

                String userId = claims.getSubject();
                String role = claims.get("role", String.class);

                // Cria autenticação com a role do token
                var authority = new SimpleGrantedAuthority("ROLE_" + role);
                var authentication = new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        List.of(authority)
                );
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (TokenExpiredException | JwtException ex) {
                log.debug("JWT inválido na requisição {}: {}", request.getRequestURI(), ex.getMessage());
                // Não lança exceção — deixa o SecurityContext vazio e o Spring retorna 401
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrai o token do header Authorization, removendo o prefixo "Bearer ".
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }
}
