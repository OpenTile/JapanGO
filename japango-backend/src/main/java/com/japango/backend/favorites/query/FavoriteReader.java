package com.japango.backend.favorites.query;

import java.util.List;

public interface FavoriteReader {
    List<FavoritePlaceResponse> findByUserId(String userId);
}
