package com.abc.corporation.exception;

/**
 * Exception thrown during data export operations.
 */
public class ExportException extends RuntimeException {
    
    public ExportException(String message) {
        super(message);
    }
    
    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }
}



