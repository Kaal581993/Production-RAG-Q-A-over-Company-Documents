package com.llm.app.model;

public record Citation(
        int ref,
        String docId,
        String title,
        String chunkId,
        String excerpt
) {
}
