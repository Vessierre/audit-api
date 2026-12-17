package com.auditoria.ai.service;

import com.auditoria.ai.dto.ScoreRequest;
import com.auditoria.ai.dto.ScoreResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ScoreService {

    private static final RowMapper<ScoreResponse> SCORE_ROW_MAPPER = (resultSet, rowNumber) ->
            new ScoreResponse(resultSet.getInt("score"), resultSet.getTimestamp("scored_at").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public ScoreService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ScoreResponse save(ScoreRequest request) {
        return jdbcTemplate.queryForObject("""
                INSERT INTO score_record (id, score, scored_at)
                VALUES (1, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (id) DO UPDATE
                SET score = EXCLUDED.score, scored_at = CURRENT_TIMESTAMP
                RETURNING score, scored_at
                """, SCORE_ROW_MAPPER, request.score());
    }

    public Optional<ScoreResponse> getCurrent() {
        List<ScoreResponse> results = jdbcTemplate.query(
                "SELECT score, scored_at FROM score_record WHERE id = 1",
                SCORE_ROW_MAPPER
        );
        return results.stream().findFirst();
    }
}