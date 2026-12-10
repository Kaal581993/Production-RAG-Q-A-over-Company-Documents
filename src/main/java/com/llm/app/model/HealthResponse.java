package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record HealthResponse(
        String status,
        String database,
        String embeddingModel
) {}
