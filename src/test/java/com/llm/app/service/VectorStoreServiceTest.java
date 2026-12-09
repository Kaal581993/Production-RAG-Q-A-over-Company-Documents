package com.llm.app.service;

import com.llm.app.model.DocumentChunk;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VectorStoreServiceTest {

    @Mock
    private EmbeddingStore<dev.langchain4j.data.segment.TextSegment> embeddingStore;

    private VectorStoreService vectorStoreService;

    @BeforeEach
    void setUp() {
        vectorStoreService = new VectorStoreService(embeddingStore, "document_chunks", "cosine", 5);
    }

    @Test
    void testStoreWithNullList() {
        assertDoesNotThrow(() -> vectorStoreService.store(null));
    }

    @Test
    void testStoreWithEmptyList() {
        assertDoesNotThrow(() -> vectorStoreService.store(List.of()));
    }

    @Test
    void testStoreWithSingleChunk() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1, 0.2, 0.3};
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Sample text", embedding
        );
        
        assertDoesNotThrow(() -> vectorStoreService.store(List.of(chunk)));
    }

    @Test
    void testStoreWithMultipleChunks() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1, 0.2, 0.3};
        DocumentChunk chunk1 = new DocumentChunk(
            "chunk1", "doc1", "Title1", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text 1", embedding
        );
        DocumentChunk chunk2 = new DocumentChunk(
            "chunk2", "doc2", "Title2", "IT", "Public",
            List.of("employee"), timestamp, "", "Text 2", embedding
        );
        
        assertDoesNotThrow(() -> vectorStoreService.store(List.of(chunk1, chunk2)));
    }

    @Test
    void testStoreWithNullEmbedding() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", null
        );
        
        assertThrows(NullPointerException.class, () -> vectorStoreService.store(List.of(chunk)));
    }

    @Test
    void testSearchWithNullVector() {
        List<com.llm.app.model.SearchResult> results = vectorStoreService.search(null, "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithEmptyVector() {
        List<com.llm.app.model.SearchResult> results = vectorStoreService.search(new double[]{}, "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithNullUserRole() {
        List<com.llm.app.model.SearchResult> results = vectorStoreService.search(new double[]{0.1}, null, 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithEmptyUserRole() {
        List<com.llm.app.model.SearchResult> results = vectorStoreService.search(new double[]{0.1}, "", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithBlankUserRole() {
        List<com.llm.app.model.SearchResult> results = vectorStoreService.search(new double[]{0.1}, "   ", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchHandlesException() {
        double[] queryVector = new double[]{0.1, 0.2, 0.3};
        
        when(embeddingStore.search(any())).thenThrow(new RuntimeException("Search failed"));
        
        List<com.llm.app.model.SearchResult> results = vectorStoreService.search(queryVector, "admin", 5);
        
        assertTrue(results.isEmpty());
    }
}
