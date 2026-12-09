package com.japango.backend.favorites.command;

import com.japango.backend.catalog.PlaceLookup;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AddFavoriteUseCaseTest {

    @Test
    void doesNotAddFavoriteWhenPlaceDoesNotExist() {
        PlaceLookup places = id -> false;
        FavoriteAdder favorites = (userId, placeId) -> {
            fail("A missing place must not be added to favorites");
        };

        AddFavoriteUseCase useCase = new AddFavoriteUseCase(places, favorites);

        boolean added = useCase.execute("test-user", "no-such-place");

        assertFalse(added);
    }

    @Test
    void addsTheExistingPlaceForTheRequestedUser() {
        List<List<String>> additions = new ArrayList<>();
        PlaceLookup places = id -> "1".equals(id);
        FavoriteAdder favorites = (userId, placeId) -> additions.add(List.of(userId, placeId));
        AddFavoriteUseCase useCase = new AddFavoriteUseCase(places, favorites);

        boolean added = useCase.execute("test-user", "1");

        assertTrue(added);
        assertEquals(List.of(List.of("test-user", "1")), additions);
    }
}
