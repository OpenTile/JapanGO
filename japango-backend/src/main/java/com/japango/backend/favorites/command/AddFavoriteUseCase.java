package com.japango.backend.favorites.command;

import com.japango.backend.catalog.PlaceLookup;
import org.springframework.stereotype.Service;

@Service
public class AddFavoriteUseCase {
    private final PlaceLookup places;
    private final FavoriteAdder favorites;

    public AddFavoriteUseCase(PlaceLookup places, FavoriteAdder favorites) {
        this.places = places;
        this.favorites = favorites;
    }

    public boolean execute(String userId, String placeId) {
        if (!places.existsById(placeId)) {
            return false;
        }

        favorites.add(userId, placeId);
        return true;
    }
}
