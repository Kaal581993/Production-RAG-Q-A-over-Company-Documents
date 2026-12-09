package com.llm.app.model;

import java.util.Map;

public record TraceResponse(
        String traceId,
        String question,
        String userRole,
        String answer,
        Map<String, Long> stageLatencies,
        long totalLatency
) {}
