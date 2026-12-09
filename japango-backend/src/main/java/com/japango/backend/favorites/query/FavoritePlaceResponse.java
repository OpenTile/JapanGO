package com.japango.backend.favorites.query;

import com.japango.backend.catalog.PlaceResponse;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

public record FavoritePlaceResponse(
        @JsonUnwrapped PlaceResponse place,
        String note
) {}
