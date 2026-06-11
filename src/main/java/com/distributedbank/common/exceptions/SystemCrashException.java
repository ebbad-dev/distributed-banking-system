package com.distributedbank.common.exceptions;

import java.time.LocalDateTime;

/**
 * Exception thrown when system crash occurs during transaction
 * Indicates critical system failure requiring rollback
 */
public class SystemCrashException extends RuntimeException {

    private LocalDateTime timestamp;
    private String failureCode;

    public SystemCrashException(String message, LocalDateTime timestamp) {
        super(message);
        this.timestamp = timestamp;
        this.failureCode = "SYS_CRASH_" + System.currentTimeMillis();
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