package com.llm.app.service;

import com.llm.app.model.DocumentChunk;
import com.llm.app.model.RawDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ChunkingServiceTest {

    private ChunkingService chunkingService;
    private Timestamp timestamp;

    @BeforeEach
    void setUp() {
        chunkingService = new ChunkingService();
        timestamp = new Timestamp(System.currentTimeMillis());
    }

    @Test
    void testChunkWithNullDocument() {
        List<DocumentChunk> chunks = chunkingService.chunk(
            null, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertTrue(chunks.isEmpty());
    }

    @Test
    void testChunkWithNullContent() {
        RawDocument doc = new RawDocument("file.txt", "/path", null, "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertTrue(chunks.isEmpty());
    }

    @Test
    void testChunkWithEmptyContent() {
        RawDocument doc = new RawDocument("file.txt", "/path", "", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertTrue(chunks.isEmpty());
    }

    @Test
    void testChunkWithBlankContent() {
        RawDocument doc = new RawDocument("file.txt", "/path", "   ", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertTrue(chunks.isEmpty());
    }

    @Test
    void testChunkWithSimpleText() {
        RawDocument doc = new RawDocument(
            "file.txt", "/path", "This is a simple document.", "Title", "txt", timestamp
        );
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertEquals(1, chunks.size());
        assertEquals("doc1:0", chunks.get(0).chunkId());
        assertEquals("doc1", chunks.get(0).docId());
    }

    @Test
    void testChunkWithMarkdownHeading() {
        RawDocument doc = new RawDocument(
            "file.md", "/path", "# Heading 1\n\nContent under heading 1.", "Title", "md", timestamp
        );
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertEquals(1, chunks.size());
        assertTrue(chunks.get(0).chunkText().contains("Heading 1"));
    }

    @Test
    void testChunkWithMultipleHeadings() {
        RawDocument doc = new RawDocument(
            "file.md", "/path", "# Heading 1\nContent 1\n\n## Heading 2\nContent 2", "Title", "md", timestamp
        );
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertTrue(chunks.size() >= 1);
    }

    @Test
    void testChunkWithNullSensitivity() {
        RawDocument doc = new RawDocument("file.txt", "/path", "Content", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", null, List.of("admin"), timestamp
        );
        
        assertEquals(1, chunks.size());
        assertEquals("Restricted", chunks.get(0).sensitivity());
    }

    @Test
    void testChunkWithNullAllowedRoles() {
        RawDocument doc = new RawDocument("file.txt", "/path", "Content", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", null, timestamp
        );
        
        assertEquals(1, chunks.size());
        assertTrue(chunks.get(0).allowedRoles().isEmpty());
    }

    @Test
    void testChunkWithCodeBlock() {
        RawDocument doc = new RawDocument(
            "file.md", "/path", "# Code Example\n\n```\n# This is a comment\nconst x = 1;\n```\n", "Title", "md", timestamp
        );
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "IT", "Internal", List.of("admin"), timestamp
        );
        
        assertEquals(1, chunks.size());
        assertTrue(chunks.get(0).chunkText().contains("```"));
    }

    @Test
    void testChunkWithTable() {
        RawDocument doc = new RawDocument(
            "file.md", "/path", "| Col1 | Col2 |\n|------|------|\n| Val1 | Val2 |", "Title", "md", timestamp
        );
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "IT", "Internal", List.of("admin"), timestamp
        );
        
        assertEquals(1, chunks.size());
    }

    @Test
    void testChunkWithFallbackHeadingForTxt() {
        RawDocument doc = new RawDocument(
            "file.txt", "/path", "1.2 Section Title\n\nContent under section.", "Title", "txt", timestamp
        );
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertTrue(chunks.size() >= 1);
    }

    @Test
    void testChunkPreservesDepartment() {
        RawDocument doc = new RawDocument("file.txt", "/path", "Content", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "Finance", "Confidential", List.of("finance"), timestamp
        );
        
        assertEquals("Finance", chunks.get(0).department());
    }

    @Test
    void testChunkPreservesLastUpdated() {
        RawDocument doc = new RawDocument("file.txt", "/path", "Content", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertEquals(timestamp, chunks.get(0).lastUpdated());
    }

    @Test
    void testChunkEmbeddingIsNull() {
        RawDocument doc = new RawDocument("file.txt", "/path", "Content", "Title", "txt", timestamp);
        
        List<DocumentChunk> chunks = chunkingService.chunk(
            doc, "doc1", "HR", "Internal", List.of("admin"), timestamp
        );
        
        assertNull(chunks.get(0).embedding());
    }
}
