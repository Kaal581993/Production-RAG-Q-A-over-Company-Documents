package com.llm.app.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QaResponseTest {

    @Test
    void testQaResponseCreation() {
        Citation citation = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        QaResponse response = new QaResponse(
            "What is the policy?",
            "employee",
            "The policy allows...",
            List.of(citation),
            true,
            "trace123"
        );
        
        assertEquals("What is the policy?", response.question());
        assertEquals("employee", response.userRole());
        assertEquals("The policy allows...", response.answer());
        assertEquals(1, response.citations().size());
        assertTrue(response.grounded());
        assertEquals("trace123", response.traceId());
    }

    @Test
    void testQaResponseWithoutCitations() {
        QaResponse response = new QaResponse(
            "Question",
            "admin",
            "Answer",
            List.of(),
            false,
            "trace456"
        );
        
        assertTrue(response.citations().isEmpty());
        assertFalse(response.grounded());
    }

    @Test
    void testQaResponseWithMultipleCitations() {
        Citation citation1 = new Citation(1, "doc1", "Title1", "chunk1", "excerpt1");
        Citation citation2 = new Citation(2, "doc2", "Title2", "chunk2", "excerpt2");
        
        QaResponse response = new QaResponse(
            "Question",
            "manager",
            "Answer",
            List.of(citation1, citation2),
            true,
            "trace789"
        );
        
        assertEquals(2, response.citations().size());
    }

    @Test
    void testQaResponseWithNullAnswer() {
        QaResponse response = new QaResponse(
            "Question",
            "employee",
            null,
            List.of(),
            false,
            null
        );
        
        assertNull(response.answer());
        assertNull(response.traceId());
    }

    @Test
    void testQaResponseEquality() {
        Citation citation = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        QaResponse response1 = new QaResponse("Q", "role", "A", List.of(citation), true, "t1");
        QaResponse response2 = new QaResponse("Q", "role", "A", List.of(citation), true, "t1");
        
        assertEquals(response1, response2);
    }

    @Test
    void testQaResponseHashCode() {
        Citation citation = new Citation(1, "doc1", "Title", "chunk1", "excerpt");
        QaResponse response1 = new QaResponse("Q", "role", "A", List.of(citation), true, "t1");
        QaResponse response2 = new QaResponse("Q", "role", "A", List.of(citation), true, "t1");
        
        assertEquals(response1.hashCode(), response2.hashCode());
    }
}
