package com.japango.backend.catalog;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class PlaceRowMapper {
    public static final String COLUMNS = """
            id, name, name_jp, description_en, description_ru, category,
            rating, latitude, longitude, address, address_jp, city, region,
            image_urls, image_credit, image_source_url, price, hours,
            closed_days, website, phone_number, nearest_station,
            walk_from_station, tips_en, tips_ru, tags, season_recommendation
            """.strip();

    private PlaceRowMapper() {}

    public static PlaceResponse readPlace(ResultSet row) throws SQLException {
        return new PlaceResponse(
                row.getString("id"),
                row.getString("name"),
                row.getString("name_jp"),
                row.getString("description_en"),
                row.getString("description_ru"),
                row.getString("category"),
                row.getDouble("rating"),
                row.getDouble("latitude"),
                row.getDouble("longitude"),
                row.getString("address"),
                row.getString("address_jp"),
                row.getString("city"),
                row.getString("region"),
                readStrings(row, "image_urls"),
                row.getString("image_credit"),
                row.getString("image_source_url"),
                row.getString("price"),
                row.getString("hours"),
                row.getString("closed_days"),
                row.getString("website"),
                row.getString("phone_number"),
                row.getString("nearest_station"),
                row.getInt("walk_from_station"),
                row.getString("tips_en"),
                row.getString("tips_ru"),
                readStrings(row, "tags"),
                row.getString("season_recommendation")
        );
    }

    private static List<String> readStrings(ResultSet row, String column) throws SQLException {
        Array array = row.getArray(column);
        try {
            return List.of((String[]) array.getArray());
        } finally {
            array.free();
        }
    }
}
