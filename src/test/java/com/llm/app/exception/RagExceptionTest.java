package com.llm.app.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RagExceptionTest {

    @Test
    void testRagExceptionWithMessage() {
        RagException exception = new RagException("Test error message");
        
        assertEquals("Test error message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testRagExceptionWithMessageAndCause() {
        Throwable cause = new RuntimeException("Root cause");
        RagException exception = new RagException("Test error message", cause);
        
        assertEquals("Test error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testRagExceptionWithNullMessage() {
        RagException exception = new RagException((String) null);
        
        assertNull(exception.getMessage());
    }

    @Test
    void testRagExceptionWithNullCause() {
        RagException exception = new RagException("Message", null);
        
        assertEquals("Message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testRagExceptionIsRuntimeException() {
        RagException exception = new RagException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testRagExceptionCanBeThrown() {
        assertThrows(RagException.class, () -> {
            throw new RagException("Test exception");
        });
    }

    @Test
    void testRagExceptionCanBeCaught() {
        try {
            throw new RagException("Test exception");
        } catch (RagException e) {
            assertEquals("Test exception", e.getMessage());
        }
    }
}
