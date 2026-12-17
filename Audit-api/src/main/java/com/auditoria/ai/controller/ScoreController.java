package com.auditoria.ai.controller;

import com.auditoria.ai.dto.ScoreRequest;
import com.auditoria.ai.dto.ScoreResponse;
import com.auditoria.ai.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/score")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @PostMapping
    public ScoreResponse save(@Valid @RequestBody ScoreRequest request) {
        return scoreService.save(request);
    }

    @GetMapping
    public ResponseEntity<ScoreResponse> getCurrent() {
        return scoreService.getCurrent()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}