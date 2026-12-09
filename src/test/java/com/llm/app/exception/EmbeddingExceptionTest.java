package com.llm.app.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmbeddingExceptionTest {

    @Test
    void testEmbeddingExceptionWithMessage() {
        EmbeddingException exception = new EmbeddingException("Embedding generation failed");
        
        assertEquals("Embedding generation failed", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testEmbeddingExceptionWithMessageAndCause() {
        Throwable cause = new RuntimeException("API timeout");
        EmbeddingException exception = new EmbeddingException("Embedding generation failed", cause);
        
        assertEquals("Embedding generation failed", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testEmbeddingExceptionIsRagException() {
        EmbeddingException exception = new EmbeddingException("Test");
        
        assertTrue(exception instanceof RagException);
    }

    @Test
    void testEmbeddingExceptionIsRuntimeException() {
        EmbeddingException exception = new EmbeddingException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testEmbeddingExceptionCanBeThrown() {
        assertThrows(EmbeddingException.class, () -> {
            throw new EmbeddingException("Embedding failed");
        });
    }

    @Test
    void testEmbeddingExceptionCanBeCaughtAsRagException() {
        try {
            throw new EmbeddingException("Test");
        } catch (RagException e) {
            assertTrue(e instanceof EmbeddingException);
        }
    }
}
