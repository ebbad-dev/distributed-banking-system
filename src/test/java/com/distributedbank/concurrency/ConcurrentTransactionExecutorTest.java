package com.distributedbank.concurrency;

import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.transaction.model.TransactionState;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentTransactionExecutorTest {

    static class TestAccount extends Account {
        public TestAccount(Money balance) {
            super(balance, AccountState.ACTIVE);
        }
        @Override
        public double calculateInterest() { return 0.0; }
    }

    static class DummyTransaction extends Transaction {
        AtomicBoolean executed = new AtomicBoolean(false);

        public DummyTransaction() {
            super(new Money(100.0), new TestAccount(new Money(200.0)), new TestAccount(new Money(100.0)));
        }

        @Override
        public void execute() {
            executed.set(true);
        }
    }

    static class SlowTransaction extends Transaction {
        AtomicBoolean executed = new AtomicBoolean(false);
        long sleepTime;

        public SlowTransaction(long sleepTime) {
            super(new Money(100.0), new TestAccount(new Money(200.0)), new TestAccount(new Money(100.0)));
            this.sleepTime = sleepTime;
        }

        @Override
        public void execute() throws Exception {
            Thread.sleep(sleepTime);
            executed.set(true);
        }
    }

    static class FailingTransaction extends Transaction {
        AtomicBoolean failCalled = new AtomicBoolean(false);

        public FailingTransaction() {
            super(new Money(100.0), new TestAccount(new Money(200.0)), new TestAccount(new Money(100.0)));
        }

        @Override
        public void execute() throws Exception {
            throw new RuntimeException("Intentional failure");
        }

        @Override
        public void fail(String reason) {
            failCalled.set(true);
            super.fail(reason);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== ConcurrentTransactionExecutor Test ===\n");

        int passed = 0;
        int failed = 0;

        // Test 1: Basic execution
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            DummyTransaction t1 = new DummyTransaction();
            DummyTransaction t2 = new DummyTransaction();

            executor.executeTransaction(t1);
            executor.executeTransaction(t2);
            executor.executeAll();

            if (t1.executed.get() && t2.executed.get()) {
                System.out.println("✓ PASS: Basic transactions executed");
                passed++;
            } else {
                System.out.println("✗ FAIL: Basic transactions executed");
                failed++;
            }
        }

        // Test 2: Thread count cleared after executeAll
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            DummyTransaction t = new DummyTransaction();

            executor.executeTransaction(t);
            executor.executeAll();

            if (executor.getActiveThreadCount() == 0) {
                System.out.println("✓ PASS: Thread count cleared after executeAll");
                passed++;
            } else {
                System.out.println("✗ FAIL: Thread count cleared (count=" + executor.getActiveThreadCount() + ")");
                failed++;
            }
        }

        // Test 3: Null transaction handling
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            executor.executeTransaction(null);
            executor.executeAll();

            if (executor.getActiveThreadCount() == 0) {
                System.out.println("✓ PASS: Null transaction handled gracefully");
                passed++;
            } else {
                System.out.println("✗ FAIL: Null transaction handling");
                failed++;
            }
        }

        // Test 4: Exception in transaction
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            FailingTransaction ft = new FailingTransaction();

            executor.executeTransaction(ft);
            executor.executeAll();

            if (ft.failCalled.get() && ft.getState() == TransactionState.FAILED) {
                System.out.println("✓ PASS: Exception handled and fail() called");
                passed++;
            } else {
                System.out.println("✗ FAIL: Exception handling (failCalled=" + ft.failCalled.get() + ", state=" + ft.getState() + ")");
                failed++;
            }
        }

        // Test 5: Concurrent execution (verify parallelism)
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            SlowTransaction t1 = new SlowTransaction(100);
            SlowTransaction t2 = new SlowTransaction(100);

            long start = System.currentTimeMillis();
            executor.executeTransaction(t1);
            executor.executeTransaction(t2);
            executor.executeAll();
            long duration = System.currentTimeMillis() - start;

            // If executed sequentially: ~200ms, if parallel: ~100ms
            if (duration < 150 && t1.executed.get() && t2.executed.get()) {
                System.out.println("✓ PASS: Transactions execute concurrently (took " + duration + "ms)");
                passed++;
            } else {
                System.out.println("✗ FAIL: Concurrent execution (took " + duration + "ms, expected <150ms)");
                failed++;
            }
        }

        // Test 6: Multiple executeAll calls
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            DummyTransaction t1 = new DummyTransaction();

            executor.executeTransaction(t1);
            executor.executeAll();

            DummyTransaction t2 = new DummyTransaction();
            executor.executeTransaction(t2);
            executor.executeAll();

            if (t1.executed.get() && t2.executed.get() && executor.getActiveThreadCount() == 0) {
                System.out.println("✓ PASS: Multiple executeAll calls work correctly");
                passed++;
            } else {
                System.out.println("✗ FAIL: Multiple executeAll calls");
                failed++;
            }
        }

        // Test 7: Thread count tracking
        {
            ConcurrentTransactionExecutor executor = new ConcurrentTransactionExecutor();
            SlowTransaction t1 = new SlowTransaction(200);
            SlowTransaction t2 = new SlowTransaction(200);

            executor.executeTransaction(t1);
            executor.executeTransaction(t2);
            Thread.sleep(50); // Let threads start

            int count = executor.getActiveThreadCount();
            executor.executeAll();

            if (count == 2) {
                System.out.println("✓ PASS: Thread count tracking accurate");
                passed++;
            } else {
                System.out.println("✗ FAIL: Thread count (expected 2, got " + count + ")");
                failed++;
            }
        }

        System.out.println("\n--- Results ---");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
