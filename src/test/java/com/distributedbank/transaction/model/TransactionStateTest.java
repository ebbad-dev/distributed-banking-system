package com.distributedbank.transaction.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionStateTest {

    @Test
    void testEnumValues() {
        TransactionState[] states = TransactionState.values();
        assertEquals(5, states.length, "There should be 5 transaction states");
        assertEquals(TransactionState.INITIATED, TransactionState.valueOf("INITIATED"));
        assertEquals(TransactionState.PENDING, TransactionState.valueOf("PENDING"));
        assertEquals(TransactionState.COMPLETED, TransactionState.valueOf("COMPLETED"));
        assertEquals(TransactionState.FAILED, TransactionState.valueOf("FAILED"));
        assertEquals(TransactionState.ROLLED_BACK, TransactionState.valueOf("ROLLED_BACK"));
    }
}
