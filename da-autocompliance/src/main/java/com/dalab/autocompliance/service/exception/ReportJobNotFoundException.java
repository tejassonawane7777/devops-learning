package com.dalab.autocompliance.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ReportJobNotFoundException extends RuntimeException {
    public ReportJobNotFoundException(String message) {
        super(message);
    }

    public ReportJobNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
} 