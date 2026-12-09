package com.llm.app.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PermissionExceptionTest {

    @Test
    void testPermissionExceptionWithMessage() {
        PermissionException exception = new PermissionException("Access denied");
        
        assertEquals("Access denied", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testPermissionExceptionIsRagException() {
        PermissionException exception = new PermissionException("Test");
        
        assertTrue(exception instanceof RagException);
    }

    @Test
    void testPermissionExceptionIsRuntimeException() {
        PermissionException exception = new PermissionException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testPermissionExceptionCanBeThrown() {
        assertThrows(PermissionException.class, () -> {
            throw new PermissionException("Permission denied");
        });
    }

    @Test
    void testPermissionExceptionCanBeCaughtAsRagException() {
        try {
            throw new PermissionException("Test");
        } catch (RagException e) {
            assertTrue(e instanceof PermissionException);
        }
    }

    @Test
    void testPermissionExceptionWithEmptyMessage() {
        PermissionException exception = new PermissionException("");
        
        assertEquals("", exception.getMessage());
    }
}
