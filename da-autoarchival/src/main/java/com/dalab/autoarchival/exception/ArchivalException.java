package com.dalab.autoarchival.exception;

/**
 * Custom exception for errors occurring during archival or restore operations.
 */
public class ArchivalException extends Exception {

    public ArchivalException(String message) {
        super(message);
    }

    public ArchivalException(String message, Throwable cause) {
        super(message, cause);
    }
} 