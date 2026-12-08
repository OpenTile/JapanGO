package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceResponse;

import java.util.List;

public interface PlaceListReader {
    List<PlaceResponse> findAll();
}
