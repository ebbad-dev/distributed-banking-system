package com.distributedbank.failure.model;

import com.distributedbank.common.exceptions.NetworkFailureException;
import java.time.LocalDateTime;

/**
 * Represents network failure between banks
 * Throws NetworkFailureException when triggered
 */
public class NetworkFailure {

    /**
     * Trigger network failure
     * Throws NetworkFailureException
     */
    public void trigger() {
        throw new NetworkFailureException(
                "Network connection lost between banks",
                LocalDateTime.now()
        );
    }
}