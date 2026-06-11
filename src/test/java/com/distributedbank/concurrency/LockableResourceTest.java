package com.distributedbank.concurrency;

import java.util.concurrent.atomic.AtomicBoolean;

public class LockableResourceTest {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== LockableResource Test ===\n");

        int passed = 0;
        int failed = 0;

        // Test 1: Basic lock/unlock
        {
            LockableResource resource = new LockableResource("R1");
            resource.lock();

            if (resource.isLocked()) {
                resource.unlock();
                if (!resource.isLocked()) {
                    System.out.println("✓ PASS: Basic lock/unlock works");
                    passed++;
                } else {
                    System.out.println("✗ FAIL: Resource still locked after unlock");
                    failed++;
                }
            } else {
                System.out.println("✗ FAIL: Lock didn't acquire");
                failed++;
            }
        }

        // Test 2: Thread blocking on locked resource
        {
            LockableResource resource = new LockableResource("R2");
            resource.lock();

            AtomicBoolean threadAcquiredLock = new AtomicBoolean(false);
            Thread t = new Thread(() -> {
                resource.lock();
                threadAcquiredLock.set(true);
                resource.unlock();
            });

            t.start();
            Thread.sleep(100); // Give thread time to attempt lock

            if (t.isAlive() && !threadAcquiredLock.get()) {
                resource.unlock();
                t.join(1000);

                if (threadAcquiredLock.get()) {
                    System.out.println("✓ PASS: Thread blocks then acquires lock");
                    passed++;
                } else {
                    System.out.println("✗ FAIL: Thread didn't acquire lock after unlock");
                    failed++;
                }
            } else {
                System.out.println("✗ FAIL: Thread didn't block on locked resource");
                failed++;
                resource.unlock();
            }
        }

        // Test 3: tryLock success
        {
            LockableResource resource = new LockableResource("R3");

            boolean acquired = resource.tryLock(1000);

            if (acquired && resource.isLocked()) {
                System.out.println("✓ PASS: tryLock succeeds when resource available");
                passed++;
                resource.unlock();
            } else {
                System.out.println("✗ FAIL: tryLock failed when resource available");
                failed++;
            }
        }

        // Test 4: tryLock timeout (fails)
        {
            LockableResource resource = new LockableResource("R4");
            resource.lock();

            long start = System.currentTimeMillis();
            boolean acquired = resource.tryLock(100);
            long duration = System.currentTimeMillis() - start;

            resource.unlock();

            if (!acquired && duration >= 90 && duration <= 150) {
                System.out.println("✓ PASS: tryLock times out correctly (" + duration + "ms)");
                passed++;
            } else {
                System.out.println("✗ FAIL: tryLock timeout (acquired=" + acquired + ", duration=" + duration + "ms)");
                failed++;
            }
        }

        // Test 5: tryLock success after unlock
        {
            LockableResource resource = new LockableResource("R5");
            resource.lock();

            Thread t = new Thread(() -> {
                try {
                    Thread.sleep(50);
                    resource.unlock();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            t.start();
            boolean acquired = resource.tryLock(200);
            t.join();

            if (acquired && resource.isLocked()) {
                System.out.println("✓ PASS: tryLock succeeds after unlock within timeout");
                passed++;
                resource.unlock();
            } else {
                System.out.println("✗ FAIL: tryLock didn't acquire after unlock");
                failed++;
            }
        }

        // Test 6: Multiple unlock calls (idempotent)
        {
            LockableResource resource = new LockableResource("R6");
            resource.lock();
            resource.unlock();
            resource.unlock(); // Should be safe

            if (!resource.isLocked()) {
                System.out.println("✓ PASS: Multiple unlock calls safe");
                passed++;
            } else {
                System.out.println("✗ FAIL: Resource locked after multiple unlocks");
                failed++;
            }
        }

        // Test 7: getId returns correct ID
        {
            LockableResource resource = new LockableResource("TestID123");

            if ("TestID123".equals(resource.getId())) {
                System.out.println("✓ PASS: getId returns correct ID");
                passed++;
            } else {
                System.out.println("✗ FAIL: getId returned '" + resource.getId() + "'");
                failed++;
            }
        }

        // Test 8: Multiple threads competing for lock
        {
            LockableResource resource = new LockableResource("R8");
            AtomicBoolean thread1Got = new AtomicBoolean(false);
            AtomicBoolean thread2Got = new AtomicBoolean(false);

            Thread t1 = new Thread(() -> {
                resource.lock();
                thread1Got.set(true);
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                resource.unlock();
            });

            Thread t2 = new Thread(() -> {
                resource.lock();
                thread2Got.set(true);
                resource.unlock();
            });

            t1.start();
            Thread.sleep(20); // Let t1 acquire first
            t2.start();

            t1.join();
            t2.join();

            if (thread1Got.get() && thread2Got.get() && !resource.isLocked()) {
                System.out.println("✓ PASS: Multiple threads acquire lock sequentially");
                passed++;
            } else {
                System.out.println("✗ FAIL: Multiple thread competition");
                failed++;
            }
        }

        // Test 9: Interrupt during lock wait
        {
            LockableResource resource = new LockableResource("R9");
            resource.lock();

            AtomicBoolean exceptionCaught = new AtomicBoolean(false);
            Thread t = new Thread(() -> {
                try {
                    resource.lock();
                } catch (RuntimeException e) {
                    if (e.getMessage().contains("Interrupted")) {
                        exceptionCaught.set(true);
                    }
                }
            });

            t.start();
            Thread.sleep(50);
            t.interrupt();
            t.join(1000);

            resource.unlock();

            if (exceptionCaught.get()) {
                System.out.println("✓ PASS: Interrupt during lock throws exception");
                passed++;
            } else {
                System.out.println("✗ FAIL: Interrupt not handled correctly");
                failed++;
            }
        }

        // Test 10: tryLock with zero timeout
        {
            LockableResource resource = new LockableResource("R10");
            resource.lock();

            boolean acquired = resource.tryLock(0);
            resource.unlock();

            if (!acquired) {
                System.out.println("✓ PASS: tryLock with zero timeout fails immediately");
                passed++;
            } else {
                System.out.println("✗ FAIL: tryLock(0) succeeded when locked");
                failed++;
            }
        }

        System.out.println("\n--- Results ---");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
