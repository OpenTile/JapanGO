package com.japango.backend.favorites.query;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetFavoritesUseCase {
    private final FavoriteReader reader;

    public GetFavoritesUseCase(FavoriteReader reader) {
        this.reader = reader;
    }

    public List<FavoritePlaceResponse> execute(String userId) {
        return reader.findByUserId(userId);
    }
}
