package com.llm.app.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SearchExceptionTest {

    @Test
    void testSearchExceptionWithMessage() {
        SearchException exception = new SearchException("Search failed");
        
        assertEquals("Search failed", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testSearchExceptionWithMessageAndCause() {
        Throwable cause = new RuntimeException("Index corrupted");
        SearchException exception = new SearchException("Search failed", cause);
        
        assertEquals("Search failed", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testSearchExceptionIsRagException() {
        SearchException exception = new SearchException("Test");
        
        assertTrue(exception instanceof RagException);
    }

    @Test
    void testSearchExceptionIsRuntimeException() {
        SearchException exception = new SearchException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testSearchExceptionCanBeThrown() {
        assertThrows(SearchException.class, () -> {
            throw new SearchException("Search error");
        });
    }

    @Test
    void testSearchExceptionCanBeCaughtAsRagException() {
        try {
            throw new SearchException("Test");
        } catch (RagException e) {
            assertTrue(e instanceof SearchException);
        }
    }
}
