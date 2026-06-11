package com.distributedbank.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

public class LockManagerTest {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== LockManager Test ===\n");

        int passed = 0;
        int failed = 0;

        // Test 1: Singleton pattern
        {
            LockManager m1 = LockManager.getInstance();
            LockManager m2 = LockManager.getInstance();

            if (m1 == m2) {
                System.out.println("✓ PASS: Singleton pattern works");
                passed++;
            } else {
                System.out.println("✗ FAIL: Singleton pattern");
                failed++;
            }
        }

        // Test 2: Basic acquire/release
        {
            LockManager manager = LockManager.getInstance();
            String resId = "L1";

            manager.acquireLock(resId);
            boolean locked = manager.isLocked(resId);
            manager.releaseLock(resId);
            boolean unlocked = !manager.isLocked(resId);

            if (locked && unlocked) {
                System.out.println("✓ PASS: Basic acquire/release works");
                passed++;
            } else {
                System.out.println("✗ FAIL: Basic acquire/release (locked=" + locked + ", unlocked=" + unlocked + ")");
                failed++;
            }
        }

        // Test 3: tryAcquireLock fails on locked resource
        {
            LockManager manager = LockManager.getInstance();
            String resId = "L2";

            manager.acquireLock(resId);
            boolean tryLockFailed = !manager.tryAcquireLock(resId, 100);
            manager.releaseLock(resId);

            if (tryLockFailed) {
                System.out.println("✓ PASS: tryAcquireLock fails on locked resource");
                passed++;
            } else {
                System.out.println("✗ FAIL: tryAcquireLock succeeded when should fail");
                failed++;
            }
        }

        // Test 4: tryAcquireLock succeeds on unlocked resource
        {
            LockManager manager = LockManager.getInstance();
            String resId = "L3";

            boolean acquired = manager.tryAcquireLock(resId, 100);
            manager.releaseLock(resId);

            if (acquired) {
                System.out.println("✓ PASS: tryAcquireLock succeeds on unlocked resource");
                passed++;
            } else {
                System.out.println("✗ FAIL: tryAcquireLock failed when should succeed");
                failed++;
            }
        }

        // Test 5: Multiple different resources
        {
            LockManager manager = LockManager.getInstance();
            String r1 = "Multi1";
            String r2 = "Multi2";

            manager.acquireLock(r1);
            manager.acquireLock(r2);

            boolean bothLocked = manager.isLocked(r1) && manager.isLocked(r2);

            manager.releaseLock(r1);
            boolean r1Released = !manager.isLocked(r1) && manager.isLocked(r2);

            manager.releaseLock(r2);
            boolean r2Released = !manager.isLocked(r2);

            if (bothLocked && r1Released && r2Released) {
                System.out.println("✓ PASS: Multiple resources managed independently");
                passed++;
            } else {
                System.out.println("✗ FAIL: Multiple resources (bothLocked=" + bothLocked +
                        ", r1Released=" + r1Released + ", r2Released=" + r2Released + ")");
                failed++;
            }
        }

        // Test 6: Release non-acquired lock (should be safe)
        {
            LockManager manager = LockManager.getInstance();
            String resId = "NonExistent";

            try {
                manager.releaseLock(resId);
                System.out.println("✓ PASS: Releasing non-acquired lock is safe");
                passed++;
            } catch (Exception e) {
                System.out.println("✗ FAIL: Exception on releasing non-acquired lock");
                failed++;
            }
        }

        // Test 7: isLocked on non-existent resource
        {
            LockManager manager = LockManager.getInstance();
            String resId = "NeverUsed";

            boolean locked = manager.isLocked(resId);

            if (!locked) {
                System.out.println("✓ PASS: isLocked returns false for non-existent resource");
                passed++;
            } else {
                System.out.println("✗ FAIL: isLocked returned true for non-existent resource");
                failed++;
            }
        }

        // Test 8: Same resource ID creates same lock
        {
            LockManager manager = LockManager.getInstance();
            String resId = "SameID";

            manager.acquireLock(resId);
            boolean cannotLockAgain = !manager.tryAcquireLock(resId, 50);
            manager.releaseLock(resId);

            if (cannotLockAgain) {
                System.out.println("✓ PASS: Same resource ID uses same lock");
                passed++;
            } else {
                System.out.println("✗ FAIL: Same resource ID created different locks");
                failed++;
            }
        }

        // Test 9: Concurrent access to different resources
        {
            LockManager manager = LockManager.getInstance();
            String r1 = "Concurrent1";
            String r2 = "Concurrent2";

            AtomicInteger counter = new AtomicInteger(0);

            Thread t1 = new Thread(() -> {
                manager.acquireLock(r1);
                counter.incrementAndGet();
                try { Thread.sleep(50); } catch (InterruptedException e) {}
                manager.releaseLock(r1);
            });

            Thread t2 = new Thread(() -> {
                manager.acquireLock(r2);
                counter.incrementAndGet();
                try { Thread.sleep(50); } catch (InterruptedException e) {}
                manager.releaseLock(r2);
            });

            long start = System.currentTimeMillis();
            t1.start();
            t2.start();
            t1.join();
            t2.join();
            long duration = System.currentTimeMillis() - start;

            // Should run concurrently (~50ms), not sequentially (~100ms)
            if (counter.get() == 2 && duration < 80) {
                System.out.println("✓ PASS: Different resources lock independently (" + duration + "ms)");
                passed++;
            } else {
                System.out.println("✗ FAIL: Different resources blocking each other (counter=" +
                        counter.get() + ", duration=" + duration + "ms)");
                failed++;
            }
        }

        // Test 10: Concurrent access to same resource
        {
            LockManager manager = LockManager.getInstance();
            String resId = "Shared";

            AtomicInteger counter = new AtomicInteger(0);

            Thread t1 = new Thread(() -> {
                manager.acquireLock(resId);
                counter.incrementAndGet();
                try { Thread.sleep(50); } catch (InterruptedException e) {}
                manager.releaseLock(resId);
            });

            Thread t2 = new Thread(() -> {
                manager.acquireLock(resId);
                counter.incrementAndGet();
                manager.releaseLock(resId);
            });

            long start = System.currentTimeMillis();
            t1.start();
            Thread.sleep(10); // Ensure t1 gets lock first
            t2.start();
            t1.join();
            t2.join();
            long duration = System.currentTimeMillis() - start;

            // Should run sequentially (~50ms+)
            if (counter.get() == 2 && duration >= 50) {
                System.out.println("✓ PASS: Same resource blocks concurrent access (" + duration + "ms)");
                passed++;
            } else {
                System.out.println("✗ FAIL: Same resource didn't block (counter=" +
                        counter.get() + ", duration=" + duration + "ms)");
                failed++;
            }
        }

        // Test 11: tryAcquireLock timeout behavior
        {
            LockManager manager = LockManager.getInstance();
            String resId = "Timeout";

            manager.acquireLock(resId);

            long start = System.currentTimeMillis();
            boolean acquired = manager.tryAcquireLock(resId, 100);
            long duration = System.currentTimeMillis() - start;

            manager.releaseLock(resId);

            if (!acquired && duration >= 90 && duration <= 150) {
                System.out.println("✓ PASS: tryAcquireLock timeout works (" + duration + "ms)");
                passed++;
            } else {
                System.out.println("✗ FAIL: tryAcquireLock timeout (acquired=" + acquired +
                        ", duration=" + duration + "ms)");
                failed++;
            }
        }

        // Test 12: Double release is safe
        {
            LockManager manager = LockManager.getInstance();
            String resId = "DoubleRelease";

            manager.acquireLock(resId);
            manager.releaseLock(resId);
            manager.releaseLock(resId); // Double release

            boolean canLock = manager.tryAcquireLock(resId, 50);
            manager.releaseLock(resId);

            if (canLock) {
                System.out.println("✓ PASS: Double release is safe");
                passed++;
            } else {
                System.out.println("✗ FAIL: Double release caused issue");
                failed++;
            }
        }

        System.out.println("\n--- Results ---");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
