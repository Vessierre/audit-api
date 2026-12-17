package com.auditoria.ai.dto;

import java.time.Instant;

public record ScoreResponse(Integer score, Instant timestamp) {
}