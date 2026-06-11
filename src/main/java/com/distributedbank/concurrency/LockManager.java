package com.distributedbank.concurrency;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

    public class LockManager {
    
      private static volatile LockManager instance;
    
      private final Map<String, LockableResource> locks = new ConcurrentHashMap<>();
              private LockManager() {}
      
      public static LockManager getInstance() {
        if (instance == null) {
            synchronized (LockManager.class) {
                if (instance == null) {
                    instance = new LockManager();
                }
            }
        }
        return instance;
    }

    public void acquireLock(String resourceId) {
        getLock(resourceId).lock();
    }

    public boolean tryAcquireLock(String resourceId, long timeoutMillis) {
        return getLock(resourceId).tryLock(timeoutMillis);
    }
        
         public void releaseLock(String resourceId) {
        LockableResource resource = locks.get(resourceId);
        if (resource != null) {
            resource.unlock();}
    }
        
            public boolean isLocked(String resourceId) {
        LockableResource resource = locks.get(resourceId);
        return resource != null && resource.isLocked();
    }
        
         private LockableResource getLock(String resourceId) {
        return locks.computeIfAbsent(resourceId, LockableResource::new);
    }
}
