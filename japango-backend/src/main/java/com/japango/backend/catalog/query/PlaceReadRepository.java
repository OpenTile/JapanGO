package com.japango.backend.catalog.query;

import com.japango.backend.catalog.PlaceLookup;
import com.japango.backend.catalog.PlaceResponse;
import com.japango.backend.catalog.PlaceRowMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PlaceReadRepository implements PlaceListReader, PlaceDetailsReader, PlaceLookup {

    private final JdbcTemplate jdbc;

    public PlaceReadRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<PlaceResponse> findAll() {
        String sql = """
                SELECT %s
                FROM catalog_places
                ORDER BY sort_order
                """.formatted(PlaceRowMapper.COLUMNS);

        return jdbc.query(sql, (row, rowNum) -> PlaceRowMapper.readPlace(row));
    }

    @Override
    public Optional<PlaceResponse> findById(String id) {
        String sql = "SELECT %s FROM catalog_places WHERE id = ?".formatted(PlaceRowMapper.COLUMNS);
        return DataAccessUtils.optionalResult(jdbc.query(sql, (row, rowNum) -> PlaceRowMapper.readPlace(row), id));
    }

    @Override
    public boolean lockById(String id) {
        String sql = "SELECT id FROM catalog_places WHERE id = ? FOR KEY SHARE";
        return !jdbc.queryForList(sql, String.class, id).isEmpty();
    }
}
