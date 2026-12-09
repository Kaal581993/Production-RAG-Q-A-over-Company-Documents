package com.llm.app.model;

public record HealthResponse(
        String status,
        String database,
        String embeddingModel
) {}
