package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetPlacesUseCase {
    private final PlaceListReader reader;

    public GetPlacesUseCase(PlaceListReader reader) {
        this.reader = reader;
    }

    public List<PlaceResponse> execute() {
        return reader.findAll();
    }
}
