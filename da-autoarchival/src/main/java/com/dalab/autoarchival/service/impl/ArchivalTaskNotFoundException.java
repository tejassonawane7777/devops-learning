package com.dalab.autoarchival.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ArchivalTaskNotFoundException extends RuntimeException {
    public ArchivalTaskNotFoundException(String taskId, String operation) {
        super(String.format("Archival task with ID '%s' not found for operation: %s", taskId, operation));
    }
} 