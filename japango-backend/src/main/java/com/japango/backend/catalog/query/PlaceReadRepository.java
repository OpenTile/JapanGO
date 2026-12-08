package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceLookup;
import com.japango.backend.catalog.PlaceResponse;
import com.japango.backend.catalog.PlaceRowMapper;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PlaceReadRepository implements PlaceListReader, PlaceDetailsReader, PlaceLookup {

    private final JdbcTemplate jdbc;

    public PlaceReadRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<PlaceResponse> findAll() {
        String sql = """
                SELECT id, name, name_jp, description_en, description_ru, category,
                       rating, latitude, longitude, address, address_jp, city, region,
                       image_urls, image_credit, image_source_url, price, hours,
                       closed_days, website, phone_number, nearest_station,
                       walk_from_station, tips_en, tips_ru, tags, season_recommendation
                FROM catalog_places
                ORDER BY sort_order
                """;

        return jdbc.query(sql, (row, rowNum) -> PlaceRowMapper.readPlace(row));
    }

    @Override
    public PlaceResponse findById(String id) {
        String sql = "SELECT * FROM catalog_places WHERE id = ?";

        try {
            return jdbc.queryForObject(sql, (row, rowNum) -> PlaceRowMapper.readPlace(row), id);
        } catch (EmptyResultDataAccessException error) {
            return null;
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT EXISTS (SELECT 1 FROM catalog_places WHERE id = ?)";
        Boolean exists = jdbc.queryForObject(sql, Boolean.class, id);
        return Boolean.TRUE.equals(exists);
    }
}
