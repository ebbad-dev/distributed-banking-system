package com.distributedbank.concurrency;

public class DeadlockDetectorTest {

    public static void main(String[] args) {
        System.out.println("=== DeadlockDetector Test ===\n");

        int passed = 0;
        int failed = 0;

        // Test 1: Singleton pattern
        {
            DeadlockDetector d1 = DeadlockDetector.getInstance();
            DeadlockDetector d2 = DeadlockDetector.getInstance();

            if (d1 == d2) {
                System.out.println("✓ PASS: Singleton pattern works");
                passed++;
            } else {
                System.out.println("✗ FAIL: Singleton pattern");
                failed++;
            }
        }

        // Test 2: No deadlock initially
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock(); // Clear any previous state

            if (!detector.detectDeadlock()) {
                System.out.println("✓ PASS: No deadlock detected initially");
                passed++;
            } else {
                System.out.println("✗ FAIL: False deadlock detected");
                failed++;
            }
        }

        // Test 3: Linear chain (no cycle)
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T2", "T3");
            detector.addWaitForEdge("T3", "T4");

            if (!detector.detectDeadlock()) {
                System.out.println("✓ PASS: No deadlock in linear chain");
                passed++;
            } else {
                System.out.println("✗ FAIL: False deadlock in linear chain");
                failed++;
            }
        }

        // Test 4: Simple cycle (T1 -> T2 -> T1)
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T2", "T1");

            if (detector.detectDeadlock()) {
                System.out.println("✓ PASS: Simple cycle detected");
                passed++;
            } else {
                System.out.println("✗ FAIL: Simple cycle not detected");
                failed++;
            }
        }

        // Test 5: Three-way cycle
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T2", "T3");
            detector.addWaitForEdge("T3", "T1");

            if (detector.detectDeadlock()) {
                System.out.println("✓ PASS: Three-way cycle detected");
                passed++;
            } else {
                System.out.println("✗ FAIL: Three-way cycle not detected");
                failed++;
            }
        }

        // Test 6: Deadlock resolution
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T2", "T1");
            detector.resolveDeadlock();

            if (!detector.detectDeadlock()) {
                System.out.println("✓ PASS: Deadlock resolved");
                passed++;
            } else {
                System.out.println("✗ FAIL: Deadlock not resolved");
                failed++;
            }
        }

        // Test 7: removeWaitForEdge breaks cycle
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T2", "T3");
            detector.addWaitForEdge("T3", "T1");

            detector.removeWaitForEdge("T3", "T1"); // Break the cycle

            if (!detector.detectDeadlock()) {
                System.out.println("✓ PASS: removeWaitForEdge breaks cycle");
                passed++;
            } else {
                System.out.println("✗ FAIL: removeWaitForEdge didn't break cycle");
                failed++;
            }
        }

        // Test 8: removeWaitForEdge on non-existent edge
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.removeWaitForEdge("T1", "T3"); // Remove non-existent edge
            detector.removeWaitForEdge("T5", "T6"); // Remove from non-existent node

            if (!detector.detectDeadlock()) {
                System.out.println("✓ PASS: removeWaitForEdge handles non-existent edges");
                passed++;
            } else {
                System.out.println("✗ FAIL: removeWaitForEdge on non-existent edge caused issue");
                failed++;
            }
        }

        // Test 9: Self-loop detection
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T1");

            if (detector.detectDeadlock()) {
                System.out.println("✓ PASS: Self-loop detected");
                passed++;
            } else {
                System.out.println("✗ FAIL: Self-loop not detected");
                failed++;
            }
        }

        // Test 10: Complex graph with multiple components
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            // Component 1: No cycle
            detector.addWaitForEdge("A1", "A2");
            detector.addWaitForEdge("A2", "A3");

            // Component 2: Has cycle
            detector.addWaitForEdge("B1", "B2");
            detector.addWaitForEdge("B2", "B3");
            detector.addWaitForEdge("B3", "B1");

            if (detector.detectDeadlock()) {
                System.out.println("✓ PASS: Cycle detected in multi-component graph");
                passed++;
            } else {
                System.out.println("✗ FAIL: Cycle in multi-component graph not detected");
                failed++;
            }
        }

        // Test 11: Removing all edges from a node
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T1", "T3");
            detector.removeWaitForEdge("T1", "T2");
            detector.removeWaitForEdge("T1", "T3");

            if (!detector.detectDeadlock()) {
                System.out.println("✓ PASS: Removing all edges cleans up node");
                passed++;
            } else {
                System.out.println("✗ FAIL: Node cleanup after removing all edges");
                failed++;
            }
        }

        // Test 12: Large cycle
        {
            DeadlockDetector detector = DeadlockDetector.getInstance();
            detector.resolveDeadlock();

            // Create a cycle: T1->T2->T3->T4->T5->T1
            detector.addWaitForEdge("T1", "T2");
            detector.addWaitForEdge("T2", "T3");
            detector.addWaitForEdge("T3", "T4");
            detector.addWaitForEdge("T4", "T5");
            detector.addWaitForEdge("T5", "T1");

            if (detector.detectDeadlock()) {
                System.out.println("✓ PASS: Large cycle detected");
                passed++;
            } else {
                System.out.println("✗ FAIL: Large cycle not detected");
                failed++;
            }
        }

        System.out.println("\n--- Results ---");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total:  " + (passed + failed));
    }
}
