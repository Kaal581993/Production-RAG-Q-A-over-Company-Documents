package com.llm.app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TracingServiceTest {

    private TracingService tracingService;

    @BeforeEach
    void setUp() {
        tracingService = new TracingService();
    }

    @Test
    void testStartTrace() {
        String traceId = tracingService.startTrace("What is the policy?", "employee");
        
        assertNotNull(traceId);
        assertTrue(traceId.startsWith("tr_"));
        assertEquals(11, traceId.length()); // "tr_" + 8 characters
    }

    @Test
    void testStartTraceWithNullQuestion() {
        String traceId = tracingService.startTrace(null, "employee");
        
        assertNotNull(traceId);
    }

    @Test
    void testStartTraceWithNullUserRole() {
        String traceId = tracingService.startTrace("Question", null);
        
        assertNotNull(traceId);
    }

    @Test
    void testStartTraceWithBothNull() {
        String traceId = tracingService.startTrace(null, null);
        
        assertNotNull(traceId);
    }

    @Test
    void testStartTraceGeneratesUniqueIds() {
        String traceId1 = tracingService.startTrace("Question1", "role1");
        String traceId2 = tracingService.startTrace("Question2", "role2");
        
        assertNotEquals(traceId1, traceId2);
    }

    @Test
    void testRecordStage() {
        String traceId = tracingService.startTrace("Question", "role");
        
        tracingService.recordStage(traceId, "search", 1000L, 1100L);
        
        Map<String, Long> latencies = tracingService.getStageLatencies(traceId);
        assertEquals(1, latencies.size());
        assertEquals(100L, latencies.get("search"));
    }

    @Test
    void testRecordStageWithInvalidTraceId() {
        tracingService.recordStage("invalid_id", "search", 1000L, 1100L);
        
        Map<String, Long> latencies = tracingService.getStageLatencies("invalid_id");
        assertTrue(latencies.isEmpty());
    }

    @Test
    void testRecordMultipleStages() {
        String traceId = tracingService.startTrace("Question", "role");
        
        tracingService.recordStage(traceId, "search", 1000L, 1100L);
        tracingService.recordStage(traceId, "llm", 1100L, 1300L);
        tracingService.recordStage(traceId, "citation", 1300L, 1320L);
        
        Map<String, Long> latencies = tracingService.getStageLatencies(traceId);
        assertEquals(3, latencies.size());
        assertEquals(100L, latencies.get("search"));
        assertEquals(200L, latencies.get("llm"));
        assertEquals(20L, latencies.get("citation"));
    }

    @Test
    void testFinishTrace() {
        String traceId = tracingService.startTrace("Question", "role");
        tracingService.recordStage(traceId, "search", 1000L, 1100L);
        
        tracingService.finishTrace(traceId, "Answer", java.util.List.of(), 300L);
        
        Map<String, Long> latencies = tracingService.getStageLatencies(traceId);
        assertTrue(latencies.isEmpty());
    }

    @Test
    void testFinishTraceWithNullTraceId() {
        assertDoesNotThrow(() -> tracingService.finishTrace(null, "Answer", java.util.List.of(), 100L));
    }

    @Test
    void testGetStageLatenciesForNonExistentTrace() {
        Map<String, Long> latencies = tracingService.getStageLatencies("non_existent");
        
        assertTrue(latencies.isEmpty());
    }

    @Test
    void testGetStageLatenciesReturnsEmptyMapForNull() {
        Map<String, Long> latencies = tracingService.getStageLatencies(null);
        
        assertNotNull(latencies);
        assertTrue(latencies.isEmpty());
    }
}
