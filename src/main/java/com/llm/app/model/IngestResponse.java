package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record IngestResponse(
        String status,
        int documentsLoaded,
        String message
) {}
