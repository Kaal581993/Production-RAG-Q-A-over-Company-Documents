package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
import java.util.Map;

@Serdeable
public record Trace(
        String traceId,
        String question,
        String userRole,
        List<String> accessFilters,
        List<SearchResult> retrievedChunks,
        String prompt,
        String answer,
        List<Citation> citations,
        long latencyMs,
        Map<String, Long> stageLatencies
) {
}
