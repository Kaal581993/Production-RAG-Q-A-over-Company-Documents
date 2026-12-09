package com.llm.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IngestResponseTest {

    @Test
    void testIngestResponseSuccess() {
        IngestResponse response = new IngestResponse("success", 10, "Successfully loaded 10 documents");
        
        assertEquals("success", response.status());
        assertEquals(10, response.documentsLoaded());
        assertEquals("Successfully loaded 10 documents", response.message());
    }

    @Test
    void testIngestResponseError() {
        IngestResponse response = new IngestResponse("error", 0, "Ingestion failed");
        
        assertEquals("error", response.status());
        assertEquals(0, response.documentsLoaded());
        assertEquals("Ingestion failed", response.message());
    }

    @Test
    void testIngestResponseWithZeroDocuments() {
        IngestResponse response = new IngestResponse("success", 0, "No documents found");
        
        assertEquals(0, response.documentsLoaded());
    }

    @Test
    void testIngestResponseWithLargeDocumentCount() {
        IngestResponse response = new IngestResponse("success", 1000, "Loaded 1000 documents");
        
        assertEquals(1000, response.documentsLoaded());
    }

    @Test
    void testIngestResponseEquality() {
        IngestResponse response1 = new IngestResponse("success", 5, "Message");
        IngestResponse response2 = new IngestResponse("success", 5, "Message");
        
        assertEquals(response1, response2);
    }

    @Test
    void testIngestResponseHashCode() {
        IngestResponse response1 = new IngestResponse("success", 5, "Message");
        IngestResponse response2 = new IngestResponse("success", 5, "Message");
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }
}
