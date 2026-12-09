package com.llm.app.service;

import com.llm.app.model.DocumentChunk;
import com.llm.app.model.SearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HybridSearchServiceTest {

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private BM25Service bm25Service;

    @Mock
    private EmbeddingService embeddingService;

    private HybridSearchService hybridSearchService;

    @BeforeEach
    void setUp() {
        hybridSearchService = new HybridSearchService(vectorStoreService, bm25Service, embeddingService);
    }

    @Test
    void testSearchWithNullQuery() {
        List<SearchResult> results = hybridSearchService.search(null, "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithEmptyQuery() {
        List<SearchResult> results = hybridSearchService.search("", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithBlankQuery() {
        List<SearchResult> results = hybridSearchService.search("   ", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithNullUserRole() {
        List<SearchResult> results = hybridSearchService.search("query", null, 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithNullEmbedding() {
        when(embeddingService.embed(anyString())).thenReturn(null);
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchSuccess() {
        double[] queryVector = new double[]{0.1, 0.2, 0.3};
        when(embeddingService.embed(anyString())).thenReturn(queryVector);
        
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk1 = new DocumentChunk(
            "chunk1", "doc1", "Title1", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text 1", queryVector
        );
        DocumentChunk chunk2 = new DocumentChunk(
            "chunk2", "doc2", "Title2", "IT", "Public",
            List.of("employee"), timestamp, "", "Text 2", queryVector
        );
        
        SearchResult semanticResult = new SearchResult(chunk1, 0.9, 0.0, 0.0);
        SearchResult keywordResult = new SearchResult(chunk2, 0.0, 0.8, 0.0);
        
        when(vectorStoreService.search(any(), anyString(), anyInt())).thenReturn(List.of(semanticResult));
        when(bm25Service.search(anyString(), anyString(), anyInt())).thenReturn(List.of(keywordResult));
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 5);
        
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }

    @Test
    void testSearchWithOnlySemanticResults() {
        double[] queryVector = new double[]{0.1, 0.2, 0.3};
        when(embeddingService.embed(anyString())).thenReturn(queryVector);
        
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", queryVector
        );
        SearchResult semanticResult = new SearchResult(chunk, 0.9, 0.0, 0.0);
        
        when(vectorStoreService.search(any(), anyString(), anyInt())).thenReturn(List.of(semanticResult));
        when(bm25Service.search(anyString(), anyString(), anyInt())).thenReturn(List.of());
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 5);
        
        assertEquals(1, results.size());
    }

    @Test
    void testSearchWithOnlyKeywordResults() {
        double[] queryVector = new double[]{0.1, 0.2, 0.3};
        when(embeddingService.embed(anyString())).thenReturn(queryVector);
        
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", queryVector
        );
        SearchResult keywordResult = new SearchResult(chunk, 0.0, 0.8, 0.0);
        
        when(vectorStoreService.search(any(), anyString(), anyInt())).thenReturn(List.of());
        when(bm25Service.search(anyString(), anyString(), anyInt())).thenReturn(List.of(keywordResult));
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 5);
        
        assertEquals(1, results.size());
    }

    @Test
    void testSearchWithNoResults() {
        double[] queryVector = new double[]{0.1, 0.2, 0.3};
        when(embeddingService.embed(anyString())).thenReturn(queryVector);
        
        when(vectorStoreService.search(any(), anyString(), anyInt())).thenReturn(List.of());
        when(bm25Service.search(anyString(), anyString(), anyInt())).thenReturn(List.of());
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithException() {
        when(embeddingService.embed(anyString())).thenThrow(new RuntimeException("Embedding failed"));
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchRespectsTopK() {
        double[] queryVector = new double[]{0.1, 0.2, 0.3};
        when(embeddingService.embed(anyString())).thenReturn(queryVector);
        
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        List<SearchResult> manyResults = List.of(
            new SearchResult(new DocumentChunk("c1", "d1", "T", "HR", "Internal", List.of("admin"), timestamp, "", "T", queryVector), 0.9, 0.0, 0.0),
            new SearchResult(new DocumentChunk("c2", "d2", "T", "HR", "Internal", List.of("admin"), timestamp, "", "T", queryVector), 0.8, 0.0, 0.0),
            new SearchResult(new DocumentChunk("c3", "d3", "T", "HR", "Internal", List.of("admin"), timestamp, "", "T", queryVector), 0.7, 0.0, 0.0),
            new SearchResult(new DocumentChunk("c4", "d4", "T", "HR", "Internal", List.of("admin"), timestamp, "", "T", queryVector), 0.6, 0.0, 0.0),
            new SearchResult(new DocumentChunk("c5", "d5", "T", "HR", "Internal", List.of("admin"), timestamp, "", "T", queryVector), 0.5, 0.0, 0.0),
            new SearchResult(new DocumentChunk("c6", "d6", "T", "HR", "Internal", List.of("admin"), timestamp, "", "T", queryVector), 0.4, 0.0, 0.0)
        );
        
        when(vectorStoreService.search(any(), anyString(), anyInt())).thenReturn(manyResults);
        when(bm25Service.search(anyString(), anyString(), anyInt())).thenReturn(List.of());
        
        List<SearchResult> results = hybridSearchService.search("query", "admin", 3);
        
        assertTrue(results.size() <= 3);
    }
}
