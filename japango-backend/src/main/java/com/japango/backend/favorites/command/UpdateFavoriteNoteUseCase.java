package com.japango.backend.favorites.command;

import org.springframework.stereotype.Service;

@Service
public class UpdateFavoriteNoteUseCase {
    private final FavoriteNoteUpdater favorites;

    public UpdateFavoriteNoteUseCase(FavoriteNoteUpdater favorites) {
        this.favorites = favorites;
    }

    public boolean execute(String userId, String placeId, String note) {
        if (note.isEmpty()) {
            return favorites.updateNote(userId, placeId, null);
        }

        return favorites.updateNote(userId, placeId, note);
    }
}
