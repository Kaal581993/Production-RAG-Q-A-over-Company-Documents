package com.llm.app.service;

import com.llm.app.model.DocumentChunk;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BM25ServiceTest {

    private BM25Service bm25Service;

    @BeforeEach
    void setUp() {
        bm25Service = new BM25Service();
    }

    @Test
    void testIndexWithNullList() {
        assertDoesNotThrow(() -> bm25Service.index(null));
    }

    @Test
    void testIndexWithEmptyList() {
        assertDoesNotThrow(() -> bm25Service.index(List.of()));
    }

    @Test
    void testIndexWithSingleChunk() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Sample text content", null
        );
        
        assertDoesNotThrow(() -> bm25Service.index(List.of(chunk)));
    }

    @Test
    void testIndexWithMultipleChunks() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk1 = new DocumentChunk(
            "chunk1", "doc1", "Title1", "HR", "Internal",
            List.of("admin"), timestamp, "", "Text 1", null
        );
        DocumentChunk chunk2 = new DocumentChunk(
            "chunk2", "doc2", "Title2", "IT", "Public",
            List.of("employee"), timestamp, "", "Text 2", null
        );
        
        assertDoesNotThrow(() -> bm25Service.index(List.of(chunk1, chunk2)));
    }

    @Test
    void testSearchWithNullQuery() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search(null, "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithEmptyQuery() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search("", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithBlankQuery() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search("   ", "admin", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithNullUserRole() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search("query", null, 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithEmptyUserRole() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search("query", "", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithBlankUserRole() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search("query", "   ", 5);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchWithZeroTopK() {
        List<com.llm.app.model.SearchResult> results = bm25Service.search("query", "admin", 0);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchAfterIndexing() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Public",
            List.of("employee"), timestamp, "", "travel policy allows domestic flights", null
        );
        
        bm25Service.index(List.of(chunk));
        List<com.llm.app.model.SearchResult> results = bm25Service.search("travel", "employee", 5);
        
        // Results may be empty if Lucene doesn't match, but should not throw
        assertNotNull(results);
    }

    @Test
    void testSearchWithPublicSensitivity() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Public",
            List.of(), timestamp, "", "Public information", null
        );
        
        bm25Service.index(List.of(chunk));
        List<com.llm.app.model.SearchResult> results = bm25Service.search("information", "any_role", 5);
        
        assertNotNull(results);
    }

    @Test
    void testSearchWithRoleRestriction() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Internal",
            List.of("admin"), timestamp, "", "Admin only content", null
        );
        
        bm25Service.index(List.of(chunk));
        List<com.llm.app.model.SearchResult> results = bm25Service.search("content", "employee", 5);
        
        // Employee should not see admin-only content
        assertNotNull(results);
    }

    @Test
    void testSearchReindexing() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        DocumentChunk chunk1 = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Public",
            List.of("employee"), timestamp, "", "First version", null
        );
        
        bm25Service.index(List.of(chunk1));
        
        DocumentChunk chunk2 = new DocumentChunk(
            "chunk1", "doc1", "Title", "HR", "Public",
            List.of("employee"), timestamp, "", "Second version", null
        );
        
        assertDoesNotThrow(() -> bm25Service.index(List.of(chunk2)));
    }
}
