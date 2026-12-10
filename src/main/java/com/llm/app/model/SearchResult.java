package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record SearchResult(
        DocumentChunk chunk,
        double semanticScore,
        double keywordScore,
        double fusedScore
){}