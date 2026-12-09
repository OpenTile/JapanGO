package com.japango.backend.favorites.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateFavoriteNoteRequest(
        @NotNull @Size(max = 500) String note
) {}
