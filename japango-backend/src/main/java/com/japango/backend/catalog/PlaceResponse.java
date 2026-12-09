package com.japango.backend.catalog;

import java.util.List;

public record PlaceResponse(
        String id,
        String name,
        String nameJP,
        String descriptionEN,
        String descriptionRU,
        String category,
        double rating,
        double latitude,
        double longitude,
        String address,
        String addressJP,
        String city,
        String region,
        List<String> imageURLs,
        String imageCredit,
        String imageSourceURL,
        String price,
        String hours,
        String closedDays,
        String website,
        String phoneNumber,
        String nearestStation,
        int walkFromStation,
        String tipsEN,
        String tipsRU,
        List<String> tags,
        String seasonRecommendation
) {
}
