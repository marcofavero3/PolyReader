package com.polyreader.presentation.controller;

import com.polyreader.application.dto.response.TraderResponse;
import com.polyreader.application.usecase.ManageFavoritesUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
@Tag(name = "Favoritos", description = "Gerenciamento dos traders favoritos do usuário")
@SecurityRequirement(name = "bearerAuth")
public class FavoritesController {

    private final ManageFavoritesUseCase favoritesUseCase;

    public FavoritesController(ManageFavoritesUseCase favoritesUseCase) {
        this.favoritesUseCase = favoritesUseCase;
    }

    @GetMapping
    @Operation(summary = "Listar favoritos",
               description = "Retorna os traders salvos como favoritos pelo usuário autenticado")
    public List<TraderResponse> listFavorites(Authentication auth) {
        return favoritesUseCase.listFavorites(auth.getName());
    }

    @PostMapping("/{walletAddress}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adicionar favorito",
               description = "Adiciona um trader à lista de favoritos")
    public void addFavorite(@PathVariable String walletAddress, Authentication auth) {
        favoritesUseCase.addFavorite(auth.getName(), walletAddress);
    }

    @DeleteMapping("/{walletAddress}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover favorito",
               description = "Remove um trader da lista de favoritos")
    public void removeFavorite(@PathVariable String walletAddress, Authentication auth) {
        favoritesUseCase.removeFavorite(auth.getName(), walletAddress);
    }
}
