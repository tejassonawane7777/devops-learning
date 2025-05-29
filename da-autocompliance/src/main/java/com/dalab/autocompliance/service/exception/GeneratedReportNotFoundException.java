package com.dalab.autocompliance.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class GeneratedReportNotFoundException extends RuntimeException {
    public GeneratedReportNotFoundException(String message) {
        super(message);
    }

    public GeneratedReportNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
} 