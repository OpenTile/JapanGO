package com.japango.backend.favorites.command;

import com.japango.backend.favorites.FavoriteNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UpdateFavoriteNoteUseCase {
    private final FavoriteNoteUpdater favorites;

    public UpdateFavoriteNoteUseCase(FavoriteNoteUpdater favorites) {
        this.favorites = favorites;
    }

    public void execute(String userId, String placeId, String note) {
        if (!favorites.updateNote(userId, placeId, note.isEmpty() ? null : note)) {
            throw new FavoriteNotFoundException();
        }
    }
}
