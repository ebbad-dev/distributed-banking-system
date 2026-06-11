package com.distributedbank.concurrency;
import com.distributedbank.transaction.model.Transaction;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConcurrentTransactionExecutor {
    private final List<Thread> threads = new CopyOnWriteArrayList<>();
  
    public void executeTransaction(Transaction t) {
        if (t == null) return;
        Thread thread = new Thread(() -> {
            try {
                t.execute();
            } catch (Exception e) {
                System.err.println("Transaction failed: " + e.getMessage());
                t.fail(e.getMessage());
            }
        });
        threads.add(thread);
        thread.start();
    }
  
    public void executeAll() {
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for transaction", e);
            }
        }
        threads.clear();    }

    public int getActiveThreadCount() {
        return threads.size();}
}
