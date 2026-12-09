package com.llm.app.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CitationTest {

    @Test
    void testCitationCreation() {
        Citation citation = new Citation(1, "doc1", "Test Title", "chunk1", "Sample excerpt");
        assertEquals(1, citation.ref());
        assertEquals("doc1", citation.docId());
        assertEquals("Test Title", citation.title());
        assertEquals("chunk1", citation.chunkId());
        assertEquals("Sample excerpt", citation.excerpt());
    }

    @Test
    void testCitationWithEmptyFields() {
        Citation citation = new Citation(0, "", "", "", "");
        assertEquals(0, citation.ref());
        assertEquals("", citation.docId());
        assertEquals("", citation.title());
        assertEquals("", citation.chunkId());
        assertEquals("", citation.excerpt());
    }

    @Test
    void testCitationWithNullFields() {
        Citation citation = new Citation(1, null, null, null, null);
        assertEquals(1, citation.ref());
        assertNull(citation.docId());
        assertNull(citation.title());
        assertNull(citation.chunkId());
        assertNull(citation.excerpt());
    }

    @Test
    void testCitationEquality() {
        Citation citation1 = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        Citation citation2 = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        assertEquals(citation1, citation2);
    }

    @Test
    void testCitationHashCode() {
        Citation citation1 = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        Citation citation2 = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        assertEquals(citation1.hashCode(), citation2.hashCode());
    }
}
