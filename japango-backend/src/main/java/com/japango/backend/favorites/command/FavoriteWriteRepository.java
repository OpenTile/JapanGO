package com.japango.backend.favorites.command;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FavoriteWriteRepository implements FavoriteAdder, FavoriteNoteUpdater, FavoriteRemover, FavoritesClearer {
    private final JdbcTemplate jdbc;

    public FavoriteWriteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void add(String userId, String placeId) {
        String sql = """
                INSERT INTO public.favorite_places (user_id, place_id)
                VALUES (?, ?)
                ON CONFLICT (user_id, place_id) DO NOTHING
                """;

        jdbc.update(sql, userId, placeId);
    }

    @Override
    public boolean updateNote(String userId, String placeId, String note) {
        String sql = """
            UPDATE public.favorite_places
            SET note = ?
            WHERE user_id = ?
              AND place_id = ?
            """;

        int updatedRows = jdbc.update(sql, note, userId, placeId);
        return updatedRows == 1;
    }

    @Override
    public void remove(String userId, String placeId) {
        String sql = """
            DELETE FROM public.favorite_places
            WHERE user_id = ?
              AND place_id = ?
            """;

        jdbc.update(sql, userId, placeId);
    }

    @Override
    public void removeAll(String userId) {
        String sql = "DELETE FROM public.favorite_places WHERE user_id = ?";
        jdbc.update(sql, userId);
    }
}
