package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class TraceResponseTest {

    @Test
    void testTraceResponseCreation() {
        Map<String, Long> stageLatencies = Map.of(
            "search", 100L,
            "llm", 200L
        );
        
        TraceResponse response = new TraceResponse(
            "trace123",
            "What is the policy?",
            "employee",
            "The policy allows...",
            stageLatencies,
            300L
        );
        
        assertEquals("trace123", response.traceId());
        assertEquals("What is the policy?", response.question());
        assertEquals("employee", response.userRole());
        assertEquals("The policy allows...", response.answer());
        assertEquals(stageLatencies, response.stageLatencies());
        assertEquals(300L, response.totalLatency());
    }

    @Test
    void testTraceResponseWithNullFields() {
        TraceResponse response = new TraceResponse(
            "trace456",
            null,
            null,
            null,
            Map.of(),
            0L
        );
        
        assertNull(response.question());
        assertNull(response.userRole());
        assertNull(response.answer());
    }

    @Test
    void testTraceResponseWithEmptyLatencies() {
        TraceResponse response = new TraceResponse(
            "trace789",
            "Question",
            "admin",
            "Answer",
            Map.of(),
            0L
        );
        
        assertTrue(response.stageLatencies().isEmpty());
        assertEquals(0L, response.totalLatency());
    }

    @Test
    void testTraceResponseWithHighLatency() {
        TraceResponse response = new TraceResponse(
            "trace999",
            "Complex question",
            "manager",
            "Complex answer",
            Map.of("stage1", 1000L, "stage2", 2000L),
            3000L
        );
        
        assertEquals(3000L, response.totalLatency());
    }

    @Test
    void testTraceResponseEquality() {
        Map<String, Long> latencies = Map.of("s", 100L);
        TraceResponse response1 = new TraceResponse("t1", "Q", "r", "A", latencies, 100L);
        TraceResponse response2 = new TraceResponse("t1", "Q", "r", "A", latencies, 100L);
        
        assertEquals(response1, response2);
    }

    @Test
    void testTraceResponseHashCode() {
        Map<String, Long> latencies = Map.of("s", 100L);
        TraceResponse response1 = new TraceResponse("t1", "Q", "r", "A", latencies, 100L);
        TraceResponse response2 = new TraceResponse("t1", "Q", "r", "A", latencies, 100L);
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }
}
