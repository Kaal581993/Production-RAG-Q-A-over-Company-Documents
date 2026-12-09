package com.llm.app.model;


public record SearchResult(
        DocumentChunk chunk,
        double semanticScore,
        double keywordScore,
        double fusedScore
){}