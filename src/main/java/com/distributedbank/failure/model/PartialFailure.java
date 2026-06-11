package com.distributedbank.failure.model;

import com.distributedbank.common.exceptions.PartialFailureException;
import java.time.LocalDateTime;

/**
 * Represents partial transaction failure
 * When transaction is half-completed
 */
public class PartialFailure {

    /**
     * Trigger partial failure
     * Throws PartialFailureException
     */
    public void trigger() {
        throw new PartialFailureException(
                "Transaction partially completed, rollback required",
                LocalDateTime.now()
        );
    }
}