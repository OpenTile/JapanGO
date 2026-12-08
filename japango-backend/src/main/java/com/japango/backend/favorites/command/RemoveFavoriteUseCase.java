package com.japango.backend.favorites.command;

import org.springframework.stereotype.Service;

@Service
public class RemoveFavoriteUseCase {
    private final FavoriteRemover favorites;

    public RemoveFavoriteUseCase(FavoriteRemover favorites) {
        this.favorites = favorites;
    }

    public void execute(String userId, String placeId) {
        favorites.remove(userId, placeId);
    }
}
