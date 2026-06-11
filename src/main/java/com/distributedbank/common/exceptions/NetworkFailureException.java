package com.distributedbank.common.exceptions;

import java.time.LocalDateTime;

/**
 * Exception thrown when network failure occurs between banks
 * Used for inter-bank communication failures
 */
public class NetworkFailureException extends RuntimeException {

    private LocalDateTime timestamp;
    private String failureCode;

    public NetworkFailureException(String message, LocalDateTime timestamp) {
        super(message);
        this.timestamp = timestamp;
        this.failureCode = "NET_FAIL_" + System.currentTimeMillis();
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