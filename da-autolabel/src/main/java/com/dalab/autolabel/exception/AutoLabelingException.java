package com.dalab.autolabel.exception;

/**
 * Custom exception for the AutoLabel service.
 */
public class AutoLabelingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AutoLabelingException(String message) {
        super(message);
    }

    public AutoLabelingException(String message, Throwable cause) {
        super(message, cause);
    }
} 