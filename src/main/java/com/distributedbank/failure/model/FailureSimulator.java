package com.distributedbank.failure.model;

import java.util.Random;

/**
 * Main class that coordinates all failure simulations
 * Supports network failures, system crashes, and partial failures
 * Thread-safe implementation for concurrent transaction processing
 *
 * @author Ahmad Hassan
 * @version 1.0
 */
public class FailureSimulator {
    private static final FailureSimulator instance = new FailureSimulator();
    // Attributes
    private Random random;
    private double failureRate;
    private boolean isEnabled;
    private NetworkFailure networkFailure;
    private PartialFailure partialFailure;
    private CrashFailure crashFailure;

    // Constants
    private static final double DEFAULT_FAILURE_RATE = 0.1;

    /**
     * Constructor with custom failure rate
     * @param failureRate Probability of failure (0.0 to 1.0)
     */
    private FailureSimulator() {
        this.random = new Random();
        this.failureRate = DEFAULT_FAILURE_RATE;
        this.isEnabled = true;
        this.networkFailure = new NetworkFailure();
        this.partialFailure = new PartialFailure();
        this.crashFailure = new CrashFailure();
    }

   

    public static FailureSimulator getInstance() {
        return instance;
    }

    /**
     * Simulate network failure
     * Called when inter-bank communication occurs
     */
    public void simulateNetworkFailure() {
        if (shouldTriggerFailure()) {
            networkFailure.trigger();
        }
    }

    /**
     * Simulate partial failure
     * Called when transaction is partially completed
     */
    public void simulatePartialFailure() {
        if (shouldTriggerFailure()) {
            partialFailure.trigger();
        }
    }

    /**
     * Simulate system crash
     * Called during critical operations
     */
    public void simulateSystemCrash() {
        if (shouldTriggerFailure()) {
            crashFailure.trigger();
        }
    }

    /**
     * Check if failure should occur based on failure rate
     * @return true if failure should occur
     */
    private boolean shouldTriggerFailure() {
    return isEnabled && java.util.concurrent.ThreadLocalRandom.current().nextDouble() < failureRate;
}


    /**
     * Enable or disable failure simulation
     * @param enabled true to enable, false to disable
     */
    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
    }

    /**
     * Check if failure simulation is enabled
     * @return true if enabled
     */
    public boolean isEnabled() {
        return this.isEnabled;
    }

    /**
     * Set failure rate
     * @param rate Probability of failure (0.0 to 1.0)
     */
    public void setFailureRate(double rate) {
        if (rate >= 0.0 && rate <= 1.0) {
            this.failureRate = rate;
        }
    }

    /**
     * Get current failure rate
     * @return current failure rate
     */
    public double getFailureRate() {
        return this.failureRate;
    }
}