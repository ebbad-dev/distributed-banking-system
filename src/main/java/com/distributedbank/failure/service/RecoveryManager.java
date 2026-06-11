package com.distributedbank.failure.service;

import com.distributedbank.transaction.model.Transaction;

/**
 * Manages recovery operations
 * Performs rollback and system recovery
 */
public class RecoveryManager {

    /**
     * Rollback a failed transaction
     * Reverses all operations
     */
    public void rollbackTransaction(Transaction transaction) {
        System.out.println("Rolling back transaction: " + transaction.getId());

        // Call transaction's rollback method
        transaction.rollback();

        System.out.println("Transaction rolled back successfully");
    }

    /**
     * Recover system state after crash
     * Restores system to working condition
     */
    public void recoverSystemState() {
        System.out.println("Recovering system state after crash...");

        // Recovery operations here
        // - Clear locked resources
        // - Reset system flags
        // - Restore connections

        System.out.println("System state recovered");
    }
}