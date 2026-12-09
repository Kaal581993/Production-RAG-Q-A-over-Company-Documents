package com.llm.app.model;

import java.util.List;
import java.util.Map;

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
