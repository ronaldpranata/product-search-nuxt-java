package com.example.demo.controller;

import com.example.demo.examples.ConcurrencyExamples;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Controller to demonstrate and test concurrency concepts
 */
@RestController
@RequestMapping("/api/concurrency")
@Slf4j
public class ConcurrencyDemoController {

    private final ConcurrencyExamples concurrencyExamples;

    public ConcurrencyDemoController(ConcurrencyExamples concurrencyExamples) {
        this.concurrencyExamples = concurrencyExamples;
    }

    @GetMapping("/run-all")
    public ResponseEntity<Map<String, String>> runAllExamples() {
        log.info("Running all concurrency examples...");
        
        // Run in background thread
        CompletableFuture.runAsync(() -> concurrencyExamples.runAllExamples());
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "running");
        response.put("message", "Check the console logs to see the examples running");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/thread-safety")
    public ResponseEntity<Map<String, String>> demonstrateThreadSafety() throws InterruptedException {
        log.info("Demonstrating thread safety...");
        concurrencyExamples.demonstrateThreadSafety();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/locking")
    public ResponseEntity<Map<String, String>> demonstrateLocking() throws InterruptedException {
        log.info("Demonstrating locking mechanisms...");
        concurrencyExamples.demonstrateLocking();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/read-write-lock")
    public ResponseEntity<Map<String, String>> demonstrateReadWriteLock() throws InterruptedException {
        log.info("Demonstrating ReadWriteLock...");
        concurrencyExamples.demonstrateReadWriteLock();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/semaphore")
    public ResponseEntity<Map<String, String>> demonstrateSemaphore() throws InterruptedException {
        log.info("Demonstrating Semaphore...");
        concurrencyExamples.demonstrateSemaphore();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/completable-future")
    public ResponseEntity<Map<String, String>> demonstrateCompletableFuture() 
            throws ExecutionException, InterruptedException {
        log.info("Demonstrating CompletableFuture...");
        concurrencyExamples.demonstrateCompletableFuture();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/countdown-latch")
    public ResponseEntity<Map<String, String>> demonstrateCountDownLatch() throws InterruptedException {
        log.info("Demonstrating CountDownLatch...");
        concurrencyExamples.demonstrateCountDownLatch();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cyclic-barrier")
    public ResponseEntity<Map<String, String>> demonstrateCyclicBarrier() throws InterruptedException {
        log.info("Demonstrating CyclicBarrier...");
        concurrencyExamples.demonstrateCyclicBarrier();
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "completed");
        response.put("message", "Check the console logs for results");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getConcurrencyInfo() {
        Map<String, Object> info = new HashMap<>();
        
        // Thread pool info
        info.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        info.put("activeThreads", Thread.activeCount());
        
        // Memory info
        Runtime runtime = Runtime.getRuntime();
        info.put("maxMemory", runtime.maxMemory() / (1024 * 1024) + " MB");
        info.put("totalMemory", runtime.totalMemory() / (1024 * 1024) + " MB");
        info.put("freeMemory", runtime.freeMemory() / (1024 * 1024) + " MB");
        
        // Available endpoints
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("GET /api/concurrency/run-all", "Run all concurrency examples");
        endpoints.put("GET /api/concurrency/thread-safety", "Demonstrate thread safety");
        endpoints.put("GET /api/concurrency/locking", "Demonstrate locking mechanisms");
        endpoints.put("GET /api/concurrency/read-write-lock", "Demonstrate ReadWriteLock");
        endpoints.put("GET /api/concurrency/semaphore", "Demonstrate Semaphore");
        endpoints.put("GET /api/concurrency/completable-future", "Demonstrate CompletableFuture");
        endpoints.put("GET /api/concurrency/countdown-latch", "Demonstrate CountDownLatch");
        endpoints.put("GET /api/concurrency/cyclic-barrier", "Demonstrate CyclicBarrier");
        
        info.put("endpoints", endpoints);
        
        return ResponseEntity.ok(info);
    }
}
