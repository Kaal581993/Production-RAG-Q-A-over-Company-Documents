package com.llm.app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EmbeddingServiceTest {

    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        // Create a real service without mocking the embedding model
        // This tests the service logic without external dependencies
        embeddingService = new EmbeddingService(null, "mxbai-embed-large", 384);
    }

    @Test
    void testEmbedWithNullText() {
        double[] result = embeddingService.embed(null);
        
        assertNull(result);
    }

    @Test
    void testEmbedWithEmptyText() {
        double[] result = embeddingService.embed("");
        
        assertNull(result);
    }

    @Test
    void testEmbedWithBlankText() {
        double[] result = embeddingService.embed("   ");
        
        assertNull(result);
    }

    @Test
    void testEmbedAllWithNullList() {
        List<double[]> results = embeddingService.embedAll(null);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testEmbedAllWithEmptyList() {
        List<double[]> results = embeddingService.embedAll(List.of());
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testEmbedAllWithMixedContent() {
        // Without a real embedding model, all non-null/blank texts will return null
        List<String> texts = List.of("Text 1", null, "", "Text 2", "   ");
        List<double[]> results = embeddingService.embedAll(texts);
        
        assertEquals(5, results.size());
        assertNull(results.get(0)); // No embedding model
        assertNull(results.get(1));
        assertNull(results.get(2));
        assertNull(results.get(3)); // No embedding model
        assertNull(results.get(4));
    }
}
