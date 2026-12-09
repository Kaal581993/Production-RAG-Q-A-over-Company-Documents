package com.llm.app.model;

import java.util.List;

public record QaResponse(
        String question,
        String userRole,
        String answer,
        List<Citation> citations,
        boolean grounded,
        String traceId
) {
}
