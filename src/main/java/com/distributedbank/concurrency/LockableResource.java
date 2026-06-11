package com.distributedbank.concurrency;
public class LockableResource {
    private final String resourceId;
    private boolean locked = false;
    public LockableResource(String resourceId) {
        this.resourceId = resourceId;
    }
    public synchronized void lock() {
        while (locked) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for lock", e);
            }
        }
        locked = true;
    }
    public synchronized boolean tryLock(long timeoutMillis) {
        long end = System.currentTimeMillis() + timeoutMillis;
        while (locked) {
            long remaining = end - System.currentTimeMillis();
            if (remaining <= 0) {
                return false;
            }
            try {
                wait(remaining);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        locked = true;
        return true;
    }
    public synchronized void unlock() {
        if (!locked) return;
        locked = false;
        notifyAll();
    }
    public synchronized boolean isLocked() {
        return locked;
    }
public String getId() {
        return resourceId;    }
}
