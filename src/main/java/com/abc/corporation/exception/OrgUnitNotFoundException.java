package com.abc.corporation.exception;

/**
 * Exception thrown when an organization unit is not found.
 */
public class OrgUnitNotFoundException extends RuntimeException {
    
    public OrgUnitNotFoundException(String message) {
        super(message);
    }
    
    public OrgUnitNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}



