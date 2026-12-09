package com.llm.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HealthResponseTest {

    @Test
    void testHealthResponseCreation() {
        HealthResponse response = new HealthResponse("healthy", "connected", "available");
        
        assertEquals("healthy", response.status());
        assertEquals("connected", response.database());
        assertEquals("available", response.embeddingModel());
    }

    @Test
    void testHealthResponseUnhealthy() {
        HealthResponse response = new HealthResponse("unhealthy", "disconnected", "unavailable");
        
        assertEquals("unhealthy", response.status());
        assertEquals("disconnected", response.database());
        assertEquals("unavailable", response.embeddingModel());
    }

    @Test
    void testHealthResponseWithEmptyStrings() {
        HealthResponse response = new HealthResponse("", "", "");
        
        assertEquals("", response.status());
        assertEquals("", response.database());
        assertEquals("", response.embeddingModel());
    }

    @Test
    void testHealthResponseEquality() {
        HealthResponse response1 = new HealthResponse("healthy", "connected", "available");
        HealthResponse response2 = new HealthResponse("healthy", "connected", "available");
        
        assertEquals(response1, response2);
    }

    @Test
    void testHealthResponseHashCode() {
        HealthResponse response1 = new HealthResponse("healthy", "connected", "available");
        HealthResponse response2 = new HealthResponse("healthy", "connected", "available");
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }
}
