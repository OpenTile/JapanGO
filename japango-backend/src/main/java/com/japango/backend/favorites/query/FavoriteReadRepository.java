package com.japango.backend.favorites.query;

import com.japango.backend.catalog.PlaceRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FavoriteReadRepository implements FavoriteReader {
    private final JdbcTemplate jdbc;

    public FavoriteReadRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<FavoritePlaceResponse> findByUserId(String userId) {
        String sql = """
                SELECT %s, favorite_places.note
                FROM public.favorite_places
                JOIN public.catalog_places
                    ON favorite_places.place_id = catalog_places.id
                WHERE favorite_places.user_id = ?
                ORDER BY catalog_places.sort_order
                """.formatted(PlaceRowMapper.COLUMNS);

        return jdbc.query(sql, (row, rowNum) -> new FavoritePlaceResponse(
                PlaceRowMapper.readPlace(row),
                row.getString("note")
        ), userId);
    }
}
