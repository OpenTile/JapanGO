package com.japango.backend.catalog.api;

import com.japango.backend.catalog.PlaceResponse;
import com.japango.backend.catalog.query.GetPlaceUseCase;
import com.japango.backend.catalog.query.GetPlacesUseCase;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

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
        return getPlaceUseCase.execute(id);
    }
}
