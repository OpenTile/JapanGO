package com.japango.backend.api;

import com.japango.backend.catalog.PlaceNotFoundException;
import com.japango.backend.favorites.FavoriteNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({PlaceNotFoundException.class, FavoriteNotFoundException.class})
    public ProblemDetail notFound(RuntimeException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, failure.getMessage());
    }
}
