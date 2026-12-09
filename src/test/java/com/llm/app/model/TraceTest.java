package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class TraceTest {

    @Test
    void testTraceCreation() {
        Citation citation = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1};
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", embedding
        );
        SearchResult result = new SearchResult(chunk, 0.8, 0.7, 0.9);
        
        Map<String, Long> stageLatencies = Map.of(
            "search", 100L,
            "llm", 200L
        );
        
        Trace trace = new Trace(
            "trace123",
            "What is the policy?",
            "employee",
            List.of("Internal", "Confidential"),
            List.of(result),
            "Prompt text",
            "Answer text",
            List.of(citation),
            300L,
            stageLatencies
        );
        
        assertEquals("trace123", trace.traceId());
        assertEquals("What is the policy?", trace.question());
        assertEquals("employee", trace.userRole());
        assertEquals(2, trace.accessFilters().size());
        assertEquals(1, trace.retrievedChunks().size());
        assertEquals("Prompt text", trace.prompt());
        assertEquals("Answer text", trace.answer());
        assertEquals(1, trace.citations().size());
        assertEquals(300L, trace.latencyMs());
        assertEquals(stageLatencies, trace.stageLatencies());
    }

    @Test
    void testTraceWithEmptyLists() {
        Trace trace = new Trace(
            "trace456",
            "Question",
            "admin",
            List.of(),
            List.of(),
            "",
            "",
            List.of(),
            0L,
            Map.of()
        );
        
        assertTrue(trace.accessFilters().isEmpty());
        assertTrue(trace.retrievedChunks().isEmpty());
        assertTrue(trace.citations().isEmpty());
        assertTrue(trace.stageLatencies().isEmpty());
    }

    @Test
    void testTraceWithMultipleStages() {
        Map<String, Long> stageLatencies = Map.of(
            "embedding", 50L,
            "search", 100L,
            "llm", 200L,
            "citation", 20L
        );
        
        Trace trace = new Trace(
            "trace789",
            "Q",
            "role",
            List.of(),
            List.of(),
            "P",
            "A",
            List.of(),
            370L,
            stageLatencies
        );
        
        assertEquals(4, trace.stageLatencies().size());
    }

    @Test
    void testTraceEquality() {
        Trace trace1 = new Trace(
            "t1", "Q", "role", List.of(), List.of(),
            "P", "A", List.of(), 100L, Map.of()
        );
        Trace trace2 = new Trace(
            "t1", "Q", "role", List.of(), List.of(),
            "P", "A", List.of(), 100L, Map.of()
        );
        
        assertEquals(trace1, trace2);
    }

    @Test
    void testTraceHashCode() {
        Trace trace1 = new Trace(
            "t1", "Q", "role", List.of(), List.of(),
            "P", "A", List.of(), 100L, Map.of()
        );
        Trace trace2 = new Trace(
            "t1", "Q", "role", List.of(), List.of(),
            "P", "A", List.of(), 100L, Map.of()
        );
        
        assertEquals(trace1.hashCode(), trace2.hashCode());
    }
}
