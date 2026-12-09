package com.japango.backend.favorites.command;

import org.springframework.stereotype.Service;

@Service
public class RemoveAllFavoritesUseCase {
    private final FavoritesClearer favorites;

    public RemoveAllFavoritesUseCase(FavoritesClearer favorites) {
        this.favorites = favorites;
    }

    public void execute(String userId) {
        favorites.removeAll(userId);
    }
}
