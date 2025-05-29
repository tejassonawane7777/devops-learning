package com.dalab.adminservice.exception;

// Can be a generic runtime exception or extend a more specific one if needed
public class KeycloakAdminException extends RuntimeException {
    public KeycloakAdminException(String message, Throwable cause) {
        super(message, cause);
    }
} 