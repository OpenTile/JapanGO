package com.japango.backend.favorites.command;

import com.japango.backend.catalog.PlaceLookup;
import com.japango.backend.catalog.PlaceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddFavoriteUseCase {
    private final PlaceLookup places;
    private final FavoriteAdder favorites;

    public AddFavoriteUseCase(PlaceLookup places, FavoriteAdder favorites) {
        this.places = places;
        this.favorites = favorites;
    }

    @Transactional
    public void execute(String userId, String placeId) {
        if (!places.lockById(placeId)) {
            throw new PlaceNotFoundException();
        }

        favorites.add(userId, placeId);
    }
}
