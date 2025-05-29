package com.dalab.autodelete.service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DeletionTaskNotFoundException extends RuntimeException {
    public DeletionTaskNotFoundException(String taskId, String operation) {
        super(String.format("Deletion task with ID '%s' not found for operation: %s", taskId, operation));
    }

    public DeletionTaskNotFoundException(String taskId) {
        super(String.format("Deletion task with ID '%s' not found.", taskId));
    }
} 