package com.starci.statusservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

// StatusController — 3 endpoints sharing the same contract as the TypeScript/C#/Go versions.
@RestController
@RequestMapping("/api")
public class StatusController {

    private static final Logger log = LoggerFactory.getLogger(StatusController.class);

    // requestCount counts this instance's own requests; Spring MVC is multi-threaded
// on the Tomcat pool, so we must use AtomicInteger to avoid a race condition, not a plain int.
    private final AtomicInteger requestCount = new AtomicInteger();

    // startTime to compute uptime; fixed for the instance lifetime.
    private final long startTime = System.currentTimeMillis();

    // hostname returns the container ID under Docker — a "fingerprint" to verify round-robin.
    private String hostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }

    // getStatus — health check: the node signs itself with its hostname.
    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        requestCount.incrementAndGet();
        String host = hostname();
        log.info("Request handled by: {}", host);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "ok");
        body.put("servedBy", host);
        body.put("timestamp", Instant.now().toString());
        return body;
    }

    // runHeavy — CPU-bound task to prove the LB distributes heavy work too.
    @GetMapping("/heavy")
    public Map<String, Object> runHeavy(@RequestParam(defaultValue = "1000000") long load) {
        if (load <= 0) {
            load = 1_000_000;
        }
        long start = System.currentTimeMillis();
        double result = 0;
        for (long i = 0; i < load; i++) {
            result += Math.sqrt(i) * Math.atan(i);
        }
        // consume result so the JIT keeps the loop
        if (result == Double.NaN) {
            log.debug("unreachable");
        }
        long duration = System.currentTimeMillis() - start;
        requestCount.incrementAndGet();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("servedBy", hostname());
        body.put("duration", duration + "ms");
        body.put("iterations", load);
        body.put("result", "completed");
        return body;
    }

    // getMetrics — per-instance metrics: this node's own counter + JVM heap.
    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        requestCount.incrementAndGet();
        Runtime rt = Runtime.getRuntime();
        long usedBytes = rt.totalMemory() - rt.freeMemory();
        double memoryUsageMB = Math.round(usedBytes / 1024.0 / 1024.0 * 100) / 100.0;
        long uptimeSeconds = (System.currentTimeMillis() - startTime) / 1000;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("servedBy", hostname());
        body.put("requestCount", requestCount.get());
        body.put("uptimeSeconds", uptimeSeconds);
        body.put("memoryUsageMB", memoryUsageMB);
        body.put("timestamp", Instant.now().toString());
        return body;
    }
}
