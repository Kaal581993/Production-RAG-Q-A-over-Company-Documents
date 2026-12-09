package com.llm.app.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationExceptionTest {

    @Test
    void testValidationExceptionWithMessage() {
        ValidationException exception = new ValidationException("Invalid input");
        
        assertEquals("Invalid input", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testValidationExceptionIsRagException() {
        ValidationException exception = new ValidationException("Test");
        
        assertTrue(exception instanceof RagException);
    }

    @Test
    void testValidationExceptionIsRuntimeException() {
        ValidationException exception = new ValidationException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testValidationExceptionCanBeThrown() {
        assertThrows(ValidationException.class, () -> {
            throw new ValidationException("Validation failed");
        });
    }

    @Test
    void testValidationExceptionCanBeCaughtAsRagException() {
        try {
            throw new ValidationException("Test");
        } catch (RagException e) {
            assertTrue(e instanceof ValidationException);
        }
    }

    @Test
    void testValidationExceptionWithEmptyMessage() {
        ValidationException exception = new ValidationException("");
        
        assertEquals("", exception.getMessage());
    }
}
