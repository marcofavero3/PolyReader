package com.polyreader.presentation.controller;

import com.polyreader.application.dto.request.UpdateProfileRequest;
import com.polyreader.application.dto.response.UserProfileResponse;
import com.polyreader.application.usecase.UserProfileUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuário", description = "Gerenciamento do perfil do usuário autenticado")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserProfileUseCase profileUseCase;

    public UserController(UserProfileUseCase profileUseCase) {
        this.profileUseCase = profileUseCase;
    }

    @GetMapping("/me")
    @Operation(summary = "Meu perfil", description = "Retorna os dados do usuário autenticado")
    public UserProfileResponse getMyProfile(Authentication auth) {
        return profileUseCase.getProfile(auth.getName());
    }

    @PatchMapping("/me")
    @Operation(summary = "Atualizar perfil", description = "Atualiza o nome de exibição")
    public UserProfileResponse updateMyProfile(@Valid @RequestBody UpdateProfileRequest request,
                                               Authentication auth) {
        return profileUseCase.updateProfile(auth.getName(), request);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir conta", description = "Desativa a conta (soft delete)")
    public void deleteMyAccount(Authentication auth) {
        profileUseCase.deactivateAccount(auth.getName());
    }
}
