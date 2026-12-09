package com.japango.backend.favorites.api;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.japango.backend.favorites.command.AddFavoriteUseCase;
import com.japango.backend.favorites.command.RemoveAllFavoritesUseCase;
import com.japango.backend.favorites.command.RemoveFavoriteUseCase;
import com.japango.backend.favorites.command.UpdateFavoriteNoteUseCase;
import com.japango.backend.favorites.query.FavoritePlaceResponse;
import com.japango.backend.favorites.query.GetFavoritesUseCase;

import jakarta.validation.Valid;

import java.util.List;

@RestController
public class FavoriteController {
    private final GetFavoritesUseCase getFavoritesUseCase;
    private final AddFavoriteUseCase addFavoriteUseCase;
    private final UpdateFavoriteNoteUseCase updateFavoriteNoteUseCase;
    private final RemoveFavoriteUseCase removeFavoriteUseCase;
    private final RemoveAllFavoritesUseCase removeAllFavoritesUseCase;

    public FavoriteController(
            GetFavoritesUseCase getFavoritesUseCase,
            AddFavoriteUseCase addFavoriteUseCase,
            UpdateFavoriteNoteUseCase updateFavoriteNoteUseCase,
            RemoveFavoriteUseCase removeFavoriteUseCase,
            RemoveAllFavoritesUseCase removeAllFavoritesUseCase
    ) {
        this.getFavoritesUseCase = getFavoritesUseCase;
        this.addFavoriteUseCase = addFavoriteUseCase;
        this.updateFavoriteNoteUseCase = updateFavoriteNoteUseCase;
        this.removeFavoriteUseCase = removeFavoriteUseCase;
        this.removeAllFavoritesUseCase = removeAllFavoritesUseCase;
    }

    @PatchMapping("/me/favorites/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateNote(
            @PathVariable("placeId") String placeId,
            @Valid @RequestBody UpdateFavoriteNoteRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        updateFavoriteNoteUseCase.execute(jwt.getSubject(), placeId, request.note());
    }

    @PutMapping("/me/favorites/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(@PathVariable("placeId") String placeId, @AuthenticationPrincipal Jwt jwt) {
        addFavoriteUseCase.execute(jwt.getSubject(), placeId);
    }

    @DeleteMapping("/me/favorites/{placeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("placeId") String placeId, @AuthenticationPrincipal Jwt jwt) {
        removeFavoriteUseCase.execute(jwt.getSubject(), placeId);
    }

    @DeleteMapping("/me/favorites")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAll(@AuthenticationPrincipal Jwt jwt) {
        removeAllFavoritesUseCase.execute(jwt.getSubject());
    }

    @GetMapping("/me/favorites")
    public List<FavoritePlaceResponse> getFavorites(@AuthenticationPrincipal Jwt jwt) {
        return getFavoritesUseCase.execute(jwt.getSubject());
    }
}
