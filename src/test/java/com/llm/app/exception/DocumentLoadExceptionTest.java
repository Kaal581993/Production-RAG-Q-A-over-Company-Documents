package com.llm.app.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DocumentLoadExceptionTest {

    @Test
    void testDocumentLoadExceptionWithMessage() {
        DocumentLoadException exception = new DocumentLoadException("Failed to load document");
        
        assertEquals("Failed to load document", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testDocumentLoadExceptionWithMessageAndCause() {
        Throwable cause = new RuntimeException("File not found");
        DocumentLoadException exception = new DocumentLoadException("Failed to load document", cause);
        
        assertEquals("Failed to load document", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testDocumentLoadExceptionIsRagException() {
        DocumentLoadException exception = new DocumentLoadException("Test");
        
        assertTrue(exception instanceof RagException);
    }

    @Test
    void testDocumentLoadExceptionIsRuntimeException() {
        DocumentLoadException exception = new DocumentLoadException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testDocumentLoadExceptionCanBeThrown() {
        assertThrows(DocumentLoadException.class, () -> {
            throw new DocumentLoadException("Load failed");
        });
    }

    @Test
    void testDocumentLoadExceptionCanBeCaughtAsRagException() {
        try {
            throw new DocumentLoadException("Test");
        } catch (RagException e) {
            assertTrue(e instanceof DocumentLoadException);
        }
    }
}
