package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.sql.Timestamp;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SearchResultTest {

    @Test
    void testSearchResultCreation() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        double[] embedding = new double[]{0.1, 0.2, 0.3};
        
        DocumentChunk chunk = new DocumentChunk(
            "chunk1",
            "doc1",
            "Test Document",
            "HR",
            "Internal",
            List.of("admin"),
            timestamp,
            "Section",
            "Sample text",
            embedding
        );
        
        SearchResult result = new SearchResult(chunk, 0.85, 0.75, 0.90);
        
        assertEquals(chunk, result.chunk());
        assertEquals(0.85, result.semanticScore(), 0.001);
        assertEquals(0.75, result.keywordScore(), 0.001);
        assertEquals(0.90, result.fusedScore(), 0.001);
    }

    @Test
    void testSearchResultWithZeroScores() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "IT", "Public",
            List.of(), timestamp, "", "Text", new double[]{0.1}
        );
        
        SearchResult result = new SearchResult(chunk, 0.0, 0.0, 0.0);
        
        assertEquals(0.0, result.semanticScore(), 0.001);
        assertEquals(0.0, result.keywordScore(), 0.001);
        assertEquals(0.0, result.fusedScore(), 0.001);
    }

    @Test
    void testSearchResultWithHighScores() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", new double[]{0.1}
        );
        
        SearchResult result = new SearchResult(chunk, 0.99, 0.95, 0.97);
        
        assertEquals(0.99, result.semanticScore(), 0.001);
        assertEquals(0.95, result.keywordScore(), 0.001);
        assertEquals(0.97, result.fusedScore(), 0.001);
    }

    @Test
    void testSearchResultEquality() {
        Timestamp timestamp = new Timestamp(1000L);
        double[] embedding = new double[]{0.1};
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", embedding
        );
        
        SearchResult result1 = new SearchResult(chunk, 0.8, 0.7, 0.9);
        SearchResult result2 = new SearchResult(chunk, 0.8, 0.7, 0.9);
        
        assertEquals(result1, result2);
    }

    @Test
    void testSearchResultHashCode() {
        Timestamp timestamp = new Timestamp(1000L);
        double[] embedding = new double[]{0.1};
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text", embedding
        );
        
        SearchResult result1 = new SearchResult(chunk, 0.8, 0.7, 0.9);
        SearchResult result2 = new SearchResult(chunk, 0.8, 0.7, 0.9);
        
        assertEquals(result1.hashCode(), result2.hashCode());
    }
}
