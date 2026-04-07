package com.polyreader.presentation.controller;

import com.polyreader.application.dto.request.LoginRequest;
import com.polyreader.application.dto.request.LogoutRequest;
import com.polyreader.application.dto.request.RefreshTokenRequest;
import com.polyreader.application.dto.request.RegisterRequest;
import com.polyreader.application.dto.response.AuthResponse;
import com.polyreader.application.dto.response.TokenResponse;
import com.polyreader.application.usecase.LoginUseCase;
import com.polyreader.application.usecase.LogoutUseCase;
import com.polyreader.application.usecase.RefreshTokenUseCase;
import com.polyreader.application.usecase.RegisterUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controller de autenticação — camada de roteamento HTTP puro.
 *
 * <p><b>Responsabilidade:</b> Receber a requisição HTTP, delegar ao use case correto
 * e retornar a resposta HTTP adequada. Zero lógica de negócio aqui.
 *
 * <p><b>Por que os use cases recebem DTOs e não entidades?</b>
 * Os DTOs são contratos da API — versões deles podem variar sem afetar o domínio.
 * Esta separação permite evoluir a API independentemente do modelo de domínio.
 *
 * <p>A validação (@Valid) acontece antes de chegar no use case.
 * O @RestControllerAdvice captura exceções e formata respostas de erro.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "Registro, login, refresh e logout")
public class AuthController {

    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;

    public AuthController(RegisterUseCase registerUseCase,
                          LoginUseCase loginUseCase,
                          RefreshTokenUseCase refreshTokenUseCase,
                          LogoutUseCase logoutUseCase) {
        this.registerUseCase = registerUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar novo usuário",
               description = "Cria conta e retorna tokens JWT imediatamente")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return registerUseCase.execute(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Login",
               description = "Autentica e retorna access + refresh token")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return loginUseCase.execute(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar tokens",
               description = "Usa o refresh token para obter novo par de tokens (Rotation)")
    public TokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return refreshTokenUseCase.execute(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Logout",
               description = "Revoga o refresh token. O access token expira em até 15min.")
    public void logout(@Valid @RequestBody LogoutRequest request,
                       Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        logoutUseCase.execute(request, userId);
    }
}
