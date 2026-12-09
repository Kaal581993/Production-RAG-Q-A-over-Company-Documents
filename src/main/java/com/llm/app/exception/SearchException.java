package com.llm.app.exception;

public class SearchException extends RagException {
    public SearchException(String message) {
        super(message);
    }
    public SearchException(String message, Throwable cause) {
        super(message, cause);
    }
}
