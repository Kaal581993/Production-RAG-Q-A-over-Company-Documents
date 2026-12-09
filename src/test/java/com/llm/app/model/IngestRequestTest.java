package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class IngestRequestTest {

    @Test
    void testIngestRequestCreation() {
        IngestRequest request = new IngestRequest(
            "/path/to/folder",
            "HR",
            "Internal",
            List.of("admin", "hr")
        );
        
        assertEquals("/path/to/folder", request.folderPath());
        assertEquals("HR", request.department());
        assertEquals("Internal", request.sensitivity());
        assertEquals(List.of("admin", "hr"), request.allowedRoles());
    }

    @Test
    void testIngestRequestWithEmptyAllowedRoles() {
        IngestRequest request = new IngestRequest(
            "/path/to/folder",
            "IT",
            "Public",
            List.of()
        );
        
        assertTrue(request.allowedRoles().isEmpty());
    }

    @Test
    void testIngestRequestWithSingleRole() {
        IngestRequest request = new IngestRequest(
            "/path",
            "Finance",
            "Confidential",
            List.of("admin")
        );
        
        assertEquals(1, request.allowedRoles().size());
        assertEquals("admin", request.allowedRoles().get(0));
    }

    @Test
    void testIngestRequestEquality() {
        IngestRequest request1 = new IngestRequest("/path", "HR", "Internal", List.of("admin"));
        IngestRequest request2 = new IngestRequest("/path", "HR", "Internal", List.of("admin"));
        
        assertEquals(request1, request2);
    }

    @Test
    void testIngestRequestHashCode() {
        IngestRequest request1 = new IngestRequest("/path", "HR", "Internal", List.of("admin"));
        IngestRequest request2 = new IngestRequest("/path", "HR", "Internal", List.of("admin"));
        
        assertEquals(request1.hashCode(), request2.hashCode());
    }
}
