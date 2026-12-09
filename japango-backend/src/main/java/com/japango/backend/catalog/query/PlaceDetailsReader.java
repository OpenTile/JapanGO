package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceResponse;
import java.util.Optional;

public interface PlaceDetailsReader {
    Optional<PlaceResponse> findById(String id);
}
