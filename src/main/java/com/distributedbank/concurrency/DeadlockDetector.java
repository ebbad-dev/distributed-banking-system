package com.distributedbank.concurrency;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DeadlockDetector {
    private static volatile DeadlockDetector instance;
    private final Map<String, Set<String>> waitForGraph;
  
    private DeadlockDetector() {
        this.waitForGraph = new ConcurrentHashMap<>();
    }
  
    public static DeadlockDetector getInstance() {
        if (instance == null) {
            synchronized (DeadlockDetector.class) {
                if (instance == null) {
                    instance = new DeadlockDetector();
                }
            }
        }
        return instance;
    }
  
    public boolean detectDeadlock() {
        List<String> snapshot = new ArrayList<>(waitForGraph.keySet());
        for (String node : snapshot) {
            if (hasCycle(node, new HashSet<>(), new LinkedHashSet<>())) {
                return true;            }
        }
        return false;   }
  
private boolean hasCycle(
            String node,
            Set<String> visited,
            LinkedHashSet<String> stack
    ) {
        if (stack.contains(node)) {
            logDeadlock(stack, node);
            return true;
        }
        if (visited.contains(node)) return false;
        visited.add(node);
        stack.add(node);
        Set<String> neighbors = waitForGraph.get(node);
        if (neighbors != null) {
            for (String n : neighbors) {
                if (hasCycle(n, visited, stack)) return true;
            }
        }
        stack.remove(node);
        return false;
    }
  
    private void logDeadlock(Set<String> stack, String repeatedNode) {
        System.err.println("Deadlock detected involving:");
        for (String s : stack) {
            System.err.print(s + " -> ");
        }
        System.err.println(repeatedNode);
    }

  
    public void resolveDeadlock() {
        if (detectDeadlock()) {
            waitForGraph.clear();
        }    }

    public void addWaitForEdge(String waitingThread, String holdingThread) {
        waitForGraph
                .computeIfAbsent(waitingThread, k -> ConcurrentHashMap.newKeySet())
                .add(holdingThread);
    }
  
    public void removeWaitForEdge(String waitingThread, String holdingThread) {
        Set<String> edges = waitForGraph.get(waitingThread);
        if (edges != null) {
            edges.remove(holdingThread);
            if (edges.isEmpty()) {
                waitForGraph.remove(waitingThread);     }
        }
    }
}
