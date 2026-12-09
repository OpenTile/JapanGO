package com.japango.backend.favorites.command;

public interface FavoriteNoteUpdater {
    boolean updateNote(String userId, String placeId, String note);
}
