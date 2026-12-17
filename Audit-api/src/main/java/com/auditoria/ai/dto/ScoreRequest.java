package com.auditoria.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ScoreRequest(
        @NotNull(message = "A pontuação é obrigatória.")
        @Min(value = 0, message = "A pontuação deve ser no mínimo 0.")
        @Max(value = 100, message = "A pontuação deve ser no máximo 100.")
        Integer score
) {
}