package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.sql.Timestamp;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DocumentChunkTest {

    @Test
    void testDocumentChunkCreation() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1, 0.2, 0.3};
        
        DocumentChunk chunk = new DocumentChunk(
            "chunk1",
            "doc1",
            "Test Document",
            "HR",
            "Internal",
            List.of("admin", "hr"),
            timestamp,
            "Section > Subsection",
            "Sample chunk text content",
            embedding
        );

        assertEquals("chunk1", chunk.chunkId());
        assertEquals("doc1", chunk.docId());
        assertEquals("Test Document", chunk.title());
        assertEquals("HR", chunk.department());
        assertEquals("Internal", chunk.sensitivity());
        assertEquals(List.of("admin", "hr"), chunk.allowedRoles());
        assertEquals(timestamp, chunk.lastUpdated());
        assertEquals("Section > Subsection", chunk.headingPath());
        assertEquals("Sample chunk text content", chunk.chunkText());
        assertEquals(embedding, chunk.embedding());
    }

    @Test
    void testDocumentChunkWithNullEmbedding() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        
        DocumentChunk chunk = new DocumentChunk(
            "chunk1",
            "doc1",
            "Test Document",
            "HR",
            "Internal",
            List.of("admin"),
            timestamp,
            "Section",
            "Text",
            null
        );

        assertNull(chunk.embedding());
    }

    @Test
    void testDocumentChunkWithEmptyAllowedRoles() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        
        DocumentChunk chunk = new DocumentChunk(
            "chunk1",
            "doc1",
            "Test",
            "IT",
            "Public",
            List.of(),
            timestamp,
            "",
            "Content",
            new double[]{0.1, 0.2}
        );

        assertTrue(chunk.allowedRoles().isEmpty());
    }

    @Test
    void testDocumentChunkEquality() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1, 0.2};
        
        DocumentChunk chunk1 = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "Path", "Text", embedding
        );
        DocumentChunk chunk2 = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "Path", "Text", embedding
        );
        
        assertEquals(chunk1, chunk2);
    }

    @Test
    void testDocumentChunkHashCode() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1, 0.2};
        
        DocumentChunk chunk1 = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "Path", "Text", embedding
        );
        DocumentChunk chunk2 = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "Path", "Text", embedding
        );
        
        assertEquals(chunk1.hashCode(), chunk2.hashCode());
    }
}
