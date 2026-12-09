package com.japango.backend.catalog;

import com.japango.backend.catalog.query.GetPlaceUseCase;
import com.japango.backend.catalog.query.GetPlacesUseCase;
import  org.springframework.web.bind.annotation.GetMapping;
import  org.springframework.web.bind.annotation.RestController;
import  org.springframework.web.bind.annotation.PathVariable;
import  org.springframework.http.HttpStatus;
import  org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class PlaceController {

    private final GetPlacesUseCase getPlacesUseCase;
    private final GetPlaceUseCase getPlaceUseCase;

    public PlaceController(GetPlacesUseCase getPlacesUseCase, GetPlaceUseCase getPlaceUseCase) {
        this.getPlacesUseCase = getPlacesUseCase;
        this.getPlaceUseCase = getPlaceUseCase;
    }

    @GetMapping("/places")
    public List<PlaceResponse> places() {
        return getPlacesUseCase.execute();
    }

    @GetMapping("/places/{id}")
    public PlaceResponse place(@PathVariable("id") String id) {
        PlaceResponse place = getPlaceUseCase.execute(id);

        if (place == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found");
        }

        return place;
    }
}
