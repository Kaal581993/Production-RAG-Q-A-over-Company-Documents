package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;
import java.util.List;

@Serdeable
public record QaResponse(
        String question,
        String userRole,
        String answer,
        List<Citation> citations,
        boolean grounded,
        String traceId
) {
}
