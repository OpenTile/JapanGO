package com.japango.backend.favorites;

public class FavoriteNotFoundException extends RuntimeException {
    public FavoriteNotFoundException() {
        super("Favorite not found");
    }
}
