package com.japango.backend.favorites.command;

import com.japango.backend.catalog.PlaceLookup;
import com.japango.backend.catalog.PlaceNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

class AddFavoriteUseCaseTest {

    @Test
    void doesNotAddFavoriteWhenPlaceDoesNotExist() {
        PlaceLookup places = id -> false;
        FavoriteAdder favorites = (userId, placeId) -> {
            fail("A missing place must not be added to favorites");
        };

        AddFavoriteUseCase useCase = new AddFavoriteUseCase(places, favorites);

        assertThrows(PlaceNotFoundException.class, () -> useCase.execute("test-user", "no-such-place"));
    }

    @Test
    void addsTheExistingPlaceForTheRequestedUser() {
        List<List<String>> additions = new ArrayList<>();
        PlaceLookup places = id -> "1".equals(id);
        FavoriteAdder favorites = (userId, placeId) -> additions.add(List.of(userId, placeId));
        AddFavoriteUseCase useCase = new AddFavoriteUseCase(places, favorites);

        useCase.execute("test-user", "1");
        assertEquals(List.of(List.of("test-user", "1")), additions);
    }
}
