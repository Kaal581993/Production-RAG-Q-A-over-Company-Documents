package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;
import java.util.Map;

@Serdeable
public record TraceResponse(
        String traceId,
        String question,
        String userRole,
        String answer,
        Map<String, Long> stageLatencies,
        long totalLatency
) {}
