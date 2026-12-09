package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceNotFoundException;
import com.japango.backend.catalog.PlaceResponse;
import org.springframework.stereotype.Service;

@Service
public class GetPlaceUseCase {
    private final PlaceDetailsReader reader;

    public GetPlaceUseCase(PlaceDetailsReader reader) {
        this.reader = reader;
    }

    public PlaceResponse execute(String id) {
        return reader.findById(id).orElseThrow(PlaceNotFoundException::new);
    }
}
