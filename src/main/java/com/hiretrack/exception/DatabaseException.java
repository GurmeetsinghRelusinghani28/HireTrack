package com.hiretrack.exception;

/**
 * Wraps JDBC and configuration failures so callers do not depend on SQLException.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
