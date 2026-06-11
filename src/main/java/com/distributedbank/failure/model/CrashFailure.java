package com.distributedbank.failure.model;

import com.distributedbank.common.exceptions.SystemCrashException;
import java.time.LocalDateTime;

/**
 * Represents system crash
 * Critical system failure
 */
public class CrashFailure {

    /**
     * Trigger system crash
     * Throws SystemCrashException
     */
    public void trigger() {
        throw new SystemCrashException(
                "System encountered critical error and crashed",
                LocalDateTime.now()
        );
    }
}