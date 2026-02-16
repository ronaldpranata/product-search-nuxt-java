package com.example.demo.examples;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Practical examples demonstrating Java concurrency concepts
 * Run these examples to understand how concurrent operations work
 */
@Component
@Slf4j
public class ConcurrencyExamples {

    // ============================================
    // Example 1: Thread Safety Problem
    // ============================================
    
    public static class UnsafeCounter {
        private int count = 0;
        
        public void increment() {
            count++; // NOT thread-safe!
        }
        
        public int getCount() {
            return count;
        }
    }
    
    public static class SafeCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        
        public void increment() {
            count.incrementAndGet(); // Thread-safe!
        }
        
        public int getCount() {
            return count.get();
        }
    }
    
    public void demonstrateThreadSafety() throws InterruptedException {
        log.info("=== Thread Safety Demonstration ===");
        
        UnsafeCounter unsafeCounter = new UnsafeCounter();
        SafeCounter safeCounter = new SafeCounter();
        
        int threadCount = 100;
        int incrementsPerThread = 1000;
        
        // Test unsafe counter
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    unsafeCounter.increment();
                    safeCounter.increment();
                }
                latch.countDown();
            });
        }
        
        latch.await();
        executor.shutdown();
        
        int expected = threadCount * incrementsPerThread;
        log.info("Expected count: {}", expected);
        log.info("Unsafe counter: {} (likely wrong!)", unsafeCounter.getCount());
        log.info("Safe counter: {} (correct!)", safeCounter.getCount());
    }

    // ============================================
    // Example 2: Synchronized vs Lock
    // ============================================
    
    public static class SynchronizedExample {
        private int value = 0;
        
        public synchronized void increment() {
            value++;
        }
        
        public synchronized int getValue() {
            return value;
        }
    }
    
    public static class LockExample {
        private final ReentrantLock lock = new ReentrantLock();
        private int value = 0;
        
        public void increment() {
            lock.lock();
            try {
                value++;
            } finally {
                lock.unlock();
            }
        }
        
        public int getValue() {
            lock.lock();
            try {
                return value;
            } finally {
                lock.unlock();
            }
        }
        
        public boolean tryIncrement(long timeout, TimeUnit unit) throws InterruptedException {
            if (lock.tryLock(timeout, unit)) {
                try {
                    value++;
                    return true;
                } finally {
                    lock.unlock();
                }
            }
            return false;
        }
    }
    
    public void demonstrateLocking() throws InterruptedException {
        log.info("=== Locking Demonstration ===");
        
        SynchronizedExample syncExample = new SynchronizedExample();
        LockExample lockExample = new LockExample();
        
        // Synchronized approach
        long startSync = System.nanoTime();
        runConcurrentIncrements(syncExample::increment, 10, 10000);
        long syncTime = System.nanoTime() - startSync;
        
        // Lock approach
        long startLock = System.nanoTime();
        runConcurrentIncrements(lockExample::increment, 10, 10000);
        long lockTime = System.nanoTime() - startLock;
        
        log.info("Synchronized time: {} ms", syncTime / 1_000_000);
        log.info("Lock time: {} ms", lockTime / 1_000_000);
        log.info("Synchronized value: {}", syncExample.getValue());
        log.info("Lock value: {}", lockExample.getValue());
    }

    // ============================================
    // Example 3: ReadWriteLock for Cache
    // ============================================
    
    public static class ConcurrentCache<K, V> {
        private final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();
        private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
        private final AtomicInteger readCount = new AtomicInteger(0);
        private final AtomicInteger writeCount = new AtomicInteger(0);
        
        public V get(K key) {
            rwLock.readLock().lock();
            try {
                readCount.incrementAndGet();
                return map.get(key);
            } finally {
                rwLock.readLock().unlock();
            }
        }
        
        public void put(K key, V value) {
            rwLock.writeLock().lock();
            try {
                writeCount.incrementAndGet();
                map.put(key, value);
            } finally {
                rwLock.writeLock().unlock();
            }
        }
        
        public int getReadCount() {
            return readCount.get();
        }
        
        public int getWriteCount() {
            return writeCount.get();
        }
    }
    
    public void demonstrateReadWriteLock() throws InterruptedException {
        log.info("=== ReadWriteLock Demonstration ===");
        
        ConcurrentCache<String, String> cache = new ConcurrentCache<>();
        
        // Pre-populate cache
        for (int i = 0; i < 100; i++) {
            cache.put("key" + i, "value" + i);
        }
        
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(20);
        
        // 15 readers, 5 writers
        for (int i = 0; i < 15; i++) {
            executor.submit(() -> {
                for (int j = 0; j < 1000; j++) {
                    cache.get("key" + (j % 100));
                }
                latch.countDown();
            });
        }
        
        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                for (int j = 0; j < 100; j++) {
                    cache.put("key" + j, "newValue" + j);
                }
                latch.countDown();
            });
        }
        
        latch.await();
        executor.shutdown();
        
        log.info("Read operations: {}", cache.getReadCount());
        log.info("Write operations: {}", cache.getWriteCount());
    }

    // ============================================
    // Example 4: Semaphore for Resource Limiting
    // ============================================
    
    public static class ConnectionPool {
        private final Semaphore semaphore;
        private final int maxConnections;
        private final AtomicInteger activeConnections = new AtomicInteger(0);
        
        public ConnectionPool(int maxConnections) {
            this.maxConnections = maxConnections;
            this.semaphore = new Semaphore(maxConnections);
        }
        
        public Connection acquire() throws InterruptedException {
            semaphore.acquire();
            int active = activeConnections.incrementAndGet();
            log.debug("Acquired connection. Active: {}/{}", active, maxConnections);
            return new Connection(this);
        }
        
        public boolean tryAcquire(long timeout, TimeUnit unit) throws InterruptedException {
            if (semaphore.tryAcquire(timeout, unit)) {
                activeConnections.incrementAndGet();
                return true;
            }
            return false;
        }
        
        public void release() {
            int active = activeConnections.decrementAndGet();
            semaphore.release();
            log.debug("Released connection. Active: {}/{}", active, maxConnections);
        }
        
        public int getActiveConnections() {
            return activeConnections.get();
        }
    }
    
    public static class Connection {
        private final ConnectionPool pool;
        
        public Connection(ConnectionPool pool) {
            this.pool = pool;
        }
        
        public void close() {
            pool.release();
        }
        
        public void doWork() throws InterruptedException {
            Thread.sleep(100); // Simulate work
        }
    }
    
    public void demonstrateSemaphore() throws InterruptedException {
        log.info("=== Semaphore Demonstration ===");
        
        ConnectionPool pool = new ConnectionPool(5);
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(20);
        
        for (int i = 0; i < 20; i++) {
            final int taskId = i;
            executor.submit(() -> {
                try {
                    log.info("Task {} waiting for connection...", taskId);
                    Connection conn = pool.acquire();
                    log.info("Task {} got connection!", taskId);
                    conn.doWork();
                    conn.close();
                    log.info("Task {} finished", taskId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        log.info("All tasks completed. Final active connections: {}", pool.getActiveConnections());
    }

    // ============================================
    // Example 5: CompletableFuture for Async
    // ============================================
    
    public void demonstrateCompletableFuture() throws ExecutionException, InterruptedException {
        log.info("=== CompletableFuture Demonstration ===");
        
        // Simple async operation
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            log.info("Task 1 running in thread: {}", Thread.currentThread().getName());
            sleep(1000);
            return "Result 1";
        });
        
        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            log.info("Task 2 running in thread: {}", Thread.currentThread().getName());
            sleep(1000);
            return "Result 2";
        });
        
        // Combine results
        CompletableFuture<String> combined = future1.thenCombine(future2, (r1, r2) -> {
            log.info("Combining results in thread: {}", Thread.currentThread().getName());
            return r1 + " + " + r2;
        });
        
        log.info("Combined result: {}", combined.get());
        
        // Chain operations
        CompletableFuture<Integer> chained = CompletableFuture.supplyAsync(() -> {
            log.info("Step 1: Fetch data");
            sleep(500);
            return "100";
        }).thenApply(s -> {
            log.info("Step 2: Parse data");
            return Integer.parseInt(s);
        }).thenApply(i -> {
            log.info("Step 3: Process data");
            return i * 2;
        });
        
        log.info("Chained result: {}", chained.get());
        
        // Handle multiple futures
        List<CompletableFuture<String>> futures = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            final int taskId = i;
            futures.add(CompletableFuture.supplyAsync(() -> {
                sleep(500);
                return "Task " + taskId + " completed";
            }));
        }
        
        CompletableFuture<Void> allOf = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0])
        );
        
        allOf.get();
        log.info("All async tasks completed!");
        futures.forEach(f -> {
            try {
                log.info("Result: {}", f.get());
            } catch (Exception e) {
                log.error("Error", e);
            }
        });
    }

    // ============================================
    // Example 6: CountDownLatch for Coordination
    // ============================================
    
    public void demonstrateCountDownLatch() throws InterruptedException {
        log.info("=== CountDownLatch Demonstration ===");
        
        int workerCount = 5;
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal = new CountDownLatch(workerCount);
        
        ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        
        for (int i = 0; i < workerCount; i++) {
            final int workerId = i;
            executor.submit(() -> {
                try {
                    log.info("Worker {} ready and waiting...", workerId);
                    startSignal.await(); // Wait for start signal
                    
                    log.info("Worker {} started!", workerId);
                    Thread.sleep((long) (Math.random() * 2000));
                    log.info("Worker {} finished!", workerId);
                    
                    doneSignal.countDown();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        log.info("All workers ready. Starting in 2 seconds...");
        Thread.sleep(2000);
        
        log.info("GO!");
        startSignal.countDown(); // Release all workers
        
        doneSignal.await(); // Wait for all workers to finish
        log.info("All workers completed!");
        
        executor.shutdown();
    }

    // ============================================
    // Example 7: CyclicBarrier for Phases
    // ============================================
    
    public void demonstrateCyclicBarrier() throws InterruptedException {
        log.info("=== CyclicBarrier Demonstration ===");
        
        int parties = 3;
        CyclicBarrier barrier = new CyclicBarrier(parties, () -> {
            log.info("*** All parties reached barrier! Moving to next phase ***");
        });
        
        ExecutorService executor = Executors.newFixedThreadPool(parties);
        
        for (int i = 0; i < parties; i++) {
            final int workerId = i;
            executor.submit(() -> {
                try {
                    for (int phase = 1; phase <= 3; phase++) {
                        log.info("Worker {} - Phase {} started", workerId, phase);
                        Thread.sleep((long) (Math.random() * 2000));
                        log.info("Worker {} - Phase {} completed, waiting at barrier", workerId, phase);
                        barrier.await();
                    }
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        log.info("All phases completed!");
    }

    // ============================================
    // Helper Methods
    // ============================================
    
    private void runConcurrentIncrements(Runnable task, int threads, int iterations) 
            throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                for (int j = 0; j < iterations; j++) {
                    task.run();
                }
                latch.countDown();
            });
        }
        
        latch.await();
        executor.shutdown();
    }
    
    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ============================================
    // Run All Examples
    // ============================================
    
    public void runAllExamples() {
        try {
            demonstrateThreadSafety();
            Thread.sleep(1000);
            
            demonstrateLocking();
            Thread.sleep(1000);
            
            demonstrateReadWriteLock();
            Thread.sleep(1000);
            
            demonstrateSemaphore();
            Thread.sleep(1000);
            
            demonstrateCompletableFuture();
            Thread.sleep(1000);
            
            demonstrateCountDownLatch();
            Thread.sleep(1000);
            
            demonstrateCyclicBarrier();
            
            log.info("=== All examples completed! ===");
        } catch (Exception e) {
            log.error("Error running examples", e);
        }
    }
}
