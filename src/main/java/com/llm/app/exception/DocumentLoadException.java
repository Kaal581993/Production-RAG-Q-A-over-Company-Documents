package com.llm.app.exception;

public class DocumentLoadException extends RagException {
    public DocumentLoadException(String message) {
        super(message);
    }
    public DocumentLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
