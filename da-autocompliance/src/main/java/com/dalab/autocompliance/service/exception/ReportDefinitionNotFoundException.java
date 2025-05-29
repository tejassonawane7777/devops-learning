package com.dalab.autocompliance.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ReportDefinitionNotFoundException extends RuntimeException {
    public ReportDefinitionNotFoundException(String message) {
        super(message);
    }

    public ReportDefinitionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
} 