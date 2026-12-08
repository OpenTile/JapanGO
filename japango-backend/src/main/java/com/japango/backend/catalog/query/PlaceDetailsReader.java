package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceResponse;

public interface PlaceDetailsReader {
    PlaceResponse findById(String id);
}
