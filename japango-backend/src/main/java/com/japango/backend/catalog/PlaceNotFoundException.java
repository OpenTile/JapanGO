package com.japango.backend.catalog;

public class PlaceNotFoundException extends RuntimeException {
    public PlaceNotFoundException() {
        super("Place not found");
    }
}
