package com.dalab.autodelete.exception;

/**
 * Custom exception for errors occurring during deletion operations.
 */
public class DeletionException extends Exception {

    public DeletionException(String message) {
        super(message);
    }

    public DeletionException(String message, Throwable cause) {
        super(message, cause);
    }
} 