package com.distributedbank.transaction.service;

import com.distributedbank.transaction.model.Transaction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionValidatorTest {

    static class TestTransaction extends Transaction {

        private final boolean valid;

        public TestTransaction(boolean valid) {
            super(null, null, null);
            this.valid = valid;
        }

        @Override
        public boolean isValid() {
            return valid;
        }

        @Override
        public void execute() throws Exception {

        }
    }

    @Test
    void validateReturnsFalseWhenTransactionIsNull() {
        TransactionValidator validator = new TransactionValidator();

        assertFalse(validator.validate(null));
    }

    @Test
    void validateReturnsTrueWhenTransactionIsValid() {
        TransactionValidator validator = new TransactionValidator();
        Transaction tx = new TestTransaction(true);

        assertTrue(validator.validate(tx));
    }

    @Test
    void validateReturnsFalseWhenTransactionIsInvalid() {
        TransactionValidator validator = new TransactionValidator();
        Transaction tx = new TestTransaction(false);

        assertFalse(validator.validate(tx));
    }
}