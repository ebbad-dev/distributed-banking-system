package com.distributedbank.concurrency;

import com.distributedbank.transaction.model.Transaction;
import com.distributedbank.transaction.model.TransactionState;
import com.distributedbank.account.model.Account;
import com.distributedbank.account.model.AccountState;
import com.distributedbank.common.Money;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class TransactionQueueTest {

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

    static class FailingTransaction extends Transaction {
        AtomicBoolean failCalled = new AtomicBoolean(false);

        public FailingTransaction() {
            super(new Money(100.0), new TestAccount(new Money(200.0)), new TestAccount(new Money(100.0)));
        }

        @Override
        public void execute() throws Exception {
            throw new RuntimeException("Transaction failed");
        }

        @Override
        public void fail(String reason) {
            failCalled.set(true);
            super.fail(reason);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== TransactionQueue Test ===\n");

        int passed = 0;
        int failed = 0;

        // Test 1: Basic enqueue/dequeue
        {
            TransactionQueue queue = new TransactionQueue();
            DummyTransaction t = new DummyTransaction();

            queue.enqueue(t);
            Transaction dequeued = queue.dequeue();

            if (dequeued == t) {
                System.out.println("✓ PASS: Basic enqueue/dequeue works");
                passed++;
            } else {
                System.out.println("✗ FAIL: Basic enqueue/dequeue");
                failed++;
            }
        }

        // Test 2: Dequeue from empty queue
        {
            TransactionQueue queue = new TransactionQueue();
            Transaction t = queue.dequeue();

            if (t == null) {
                System.out.println("✓ PASS: Dequeue from empty queue returns null");
                passed++;
            } else {
                System.out.println("✗ FAIL: Dequeue from empty queue returned non-null");
                failed++;
            }
        }

        // Test 3: Enqueue null transaction
        {
            TransactionQueue queue = new TransactionQueue();
            queue.enqueue(null);
            Transaction t = queue.dequeue();

            if (t == null) {
                System.out.println("✓ PASS: Enqueue null is safe (nothing added)");
                passed++;
            } else {
                System.out.println("✗ FAIL: Null was enqueued");
                failed++;
            }
        }

        // Test 4: FIFO order
        {
            TransactionQueue queue = new TransactionQueue();
            DummyTransaction t1 = new DummyTransaction();
            DummyTransaction t2 = new DummyTransaction();
            DummyTransaction t3 = new DummyTransaction();

            queue.enqueue(t1);
            queue.enqueue(t2);
            queue.enqueue(t3);

            Transaction d1 = queue.dequeue();
            Transaction d2 = queue.dequeue();
            Transaction d3 = queue.dequeue();

            if (d1 == t1 && d2 == t2 && d3 == t3) {
                System.out.println("✓ PASS: FIFO order maintained");
                passed++;
            } else {
                System.out.println("✗ FAIL: FIFO order not maintained");
                failed++;
            }
        }

        // Test 5: processNext executes transaction
        {
            TransactionQueue queue = new TransactionQueue();
            DummyTransaction t = new DummyTransaction();

            queue.enqueue(t);
            queue.processNext();

            if (t.executed.get()) {
                System.out.println("✓ PASS: processNext executes transaction");
                passed++;
            } else {
                System.out.println("✗ FAIL: processNext didn't execute transaction");
                failed++;
            }
        }

        // Test 6: processNext on empty queue
        {
            TransactionQueue queue = new TransactionQueue();

            try {
                queue.processNext(); // Should not throw
                System.out.println("✓ PASS: processNext on empty queue is safe");
                passed++;
            } catch (Exception e) {
                System.out.println("✗ FAIL: processNext on empty queue threw exception");
                failed++;
            }
        }

        // Test 7: processNext with failing transaction
        {
            TransactionQueue queue = new TransactionQueue();
            FailingTransaction ft = new FailingTransaction();

            queue.enqueue(ft);
            queue.processNext();

            if (ft.failCalled.get() && ft.getState() == TransactionState.FAILED) {
                System.out.println("✓ PASS: processNext handles failing transaction");
                passed++;
            } else {
                System.out.println("✗ FAIL: Failing transaction not handled (failCalled=" +
                        ft.failCalled.get() + ", state=" + ft.getState() + ")");
                failed++;
            }
        }

        // Test 8: processNext removes transaction from queue
        {
            TransactionQueue queue = new TransactionQueue();
            DummyTransaction t = new DummyTransaction();

            queue.enqueue(t);
            queue.processNext();
            Transaction next = queue.dequeue();

            if (next == null) {
                System.out.println("✓ PASS: processNext removes transaction from queue");
                passed++;
            } else {
                System.out.println("✗ FAIL: Transaction still in queue after processNext");
                failed++;
            }
        }

        // Test 9: Multiple processNext calls
        {
            TransactionQueue queue = new TransactionQueue();
            DummyTransaction t1 = new DummyTransaction();
            DummyTransaction t2 = new DummyTransaction();
            DummyTransaction t3 = new DummyTransaction();

            queue.enqueue(t1);
            queue.enqueue(t2);
            queue.enqueue(t3);

            queue.processNext();
            queue.processNext();
            queue.processNext();

            if (t1.executed.get() && t2.executed.get() && t3.executed.get()) {
                System.out.println("✓ PASS: Multiple processNext calls work correctly");
                passed++;
            } else {
                System.out.println("✗ FAIL: Multiple processNext (t1=" + t1.executed.get() +
                        ", t2=" + t2.executed.get() + ", t3=" + t3.executed.get() + ")");
                failed++;
            }
        }

        // Test 10: Concurrent enqueue operations
        {
            TransactionQueue queue = new TransactionQueue();
            int numThreads = 10;
            AtomicInteger enqueued = new AtomicInteger(0);

            Thread[] threads = new Thread[numThreads];
            for (int i = 0; i < numThreads; i++) {
                threads[i] = new Thread(() -> {
                    DummyTransaction t = new DummyTransaction();
                    queue.enqueue(t);
                    enqueued.incrementAndGet();
                });
            }

            for (Thread t : threads) t.start();
            for (Thread t : threads) {
                try { t.join(); } catch (InterruptedException e) {}
            }

            int dequeued = 0;
            while (queue.dequeue() != null) {
                dequeued++;
            }

            if (enqueued.get() == numThreads && dequeued == numThreads) {
                System.out.println("✓ PASS: Concurrent enqueue operations safe (enqueued=" +
                        enqueued.get() + ", dequeued=" + dequeued + ")");
                passed++;
            } else {
                System.out.println("✗ FAIL: Concurrent enqueue (enqueued=" + enqueued.get() +
                        ", dequeued=" + dequeued + ")");
                failed++;
            }
        }

        // Test 11: Concurrent dequeue operations
        {
            TransactionQueue queue = new TransactionQueue();
            int numTransactions = 20;

            for (int i = 0; i < numTransactions; i++) {
                queue.enqueue(new DummyTransaction());
            }

            AtomicInteger dequeued = new AtomicInteger(0);
            Thread[] threads = new Thread[10];

            for (int i = 0; i < threads.length; i++) {
                threads[i] = new Thread(() -> {
                    while (true) {
                        Transaction t = queue.dequeue();
                        if (t == null) break;
                        dequeued.incrementAndGet();
                    }
                });
            }

            for (Thread t : threads) t.start();
            for (Thread t : threads) {
                try { t.join(); } catch (InterruptedException e) {}
            }

            if (dequeued.get() == numTransactions) {
                System.out.println("✓ PASS: Concurrent dequeue operations safe (dequeued=" +
                        dequeued.get() + ")");
                passed++;
            } else {
                System.out.println("✗ FAIL: Concurrent dequeue (expected=" + numTransactions +
                        ", dequeued=" + dequeued.get() + ")");
                failed++;
            }
        }

        // Test 12: Concurrent enqueue/processNext
        {
            TransactionQueue queue = new TransactionQueue();
            AtomicInteger executed = new AtomicInteger(0);

            Thread producer = new Thread(() -> {
                for (int i = 0; i < 10; i++) {
                    DummyTransaction t = new DummyTransaction();
                    queue.enqueue(t);
                    try { Thread.sleep(5); } catch (InterruptedException e) {}
                }
            });

            Thread processor = new Thread(() -> {
                for (int i = 0; i < 10; i++) {
                    queue.processNext();
                    executed.incrementAndGet();
                    try { Thread.sleep(5); } catch (InterruptedException e) {}
                }
            });

            producer.start();
            processor.start();

            try {
                producer.join();
                processor.join();
            } catch (InterruptedException e) {}

            if (executed.get() == 10) {
                System.out.println("✓ PASS: Concurrent enqueue/processNext works");
                passed++;
            } else {
                System.out.println("✗ FAIL: Concurrent enqueue/processNext (executed=" +
                        executed.get() + ")");
                failed++;
            }
        }

        System.out.println("\n--- Results ---");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
