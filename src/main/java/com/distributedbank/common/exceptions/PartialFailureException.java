package com.distributedbank.common.exceptions;

import java.time.LocalDateTime;

/**
 * Exception thrown when transaction fails partially
 * Indicates rollback is required
 */
public class PartialFailureException extends RuntimeException {

    private LocalDateTime timestamp;
    private String failureCode;

    public PartialFailureException(String message, LocalDateTime timestamp) {
        super(message);
        this.timestamp = timestamp;
        this.failureCode = "PARTIAL_FAIL_" + System.currentTimeMillis();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFailureCode() {
        return failureCode;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - Code: %s",
                timestamp, getMessage(), failureCode);
    }
}