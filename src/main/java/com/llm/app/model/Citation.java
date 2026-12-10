package com.llm.app.model;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record Citation(
        int ref,
        String docId,
        String title,
        String chunkId,
        String excerpt
) {
}
