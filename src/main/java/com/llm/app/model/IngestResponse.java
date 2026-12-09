package com.llm.app.model;

public record IngestResponse(
        String status,
        int documentsLoaded,
        String message
) {}
