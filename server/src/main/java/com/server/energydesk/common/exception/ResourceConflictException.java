package com.server.energydesk.common.exception;

public class ResourceConflictException extends IllegalStateException {
    public ResourceConflictException(String message) {
        super(message);
    }
}
