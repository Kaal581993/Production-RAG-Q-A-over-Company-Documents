package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;

class DocumentMetadataTest {

    @Test
    void testDocumentMetadataCreation() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentMetadata metadata = new DocumentMetadata("Test Document", timestamp);
        
        assertEquals("Test Document", metadata.title());
        assertEquals(timestamp, metadata.lastUpdated());
    }

    @Test
    void testDocumentMetadataWithNullTitle() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentMetadata metadata = new DocumentMetadata(null, timestamp);
        
        assertNull(metadata.title());
        assertEquals(timestamp, metadata.lastUpdated());
    }

    @Test
    void testDocumentMetadataWithEmptyTitle() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentMetadata metadata = new DocumentMetadata("", timestamp);
        
        assertEquals("", metadata.title());
        assertEquals(timestamp, metadata.lastUpdated());
    }

    @Test
    void testDocumentMetadataEquality() {
        Timestamp timestamp = new Timestamp(1000L);
        DocumentMetadata metadata1 = new DocumentMetadata("Title", timestamp);
        DocumentMetadata metadata2 = new DocumentMetadata("Title", timestamp);
        
        assertEquals(metadata1, metadata2);
    }

    @Test
    void testDocumentMetadataHashCode() {
        Timestamp timestamp = new Timestamp(1000L);
        DocumentMetadata metadata1 = new DocumentMetadata("Title", timestamp);
        DocumentMetadata metadata2 = new DocumentMetadata("Title", timestamp);
        
        assertEquals(metadata1.hashCode(), metadata2.hashCode());
    }
}
