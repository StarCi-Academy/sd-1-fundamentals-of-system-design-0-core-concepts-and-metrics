// Package main — Go status service for the round-robin Load Balancer demo.
//
// 3 endpoints sharing the same contract as the TypeScript/Java/C# versions.
//   GET /api/status   -> {status, servedBy, timestamp}
//   GET /api/heavy    -> {servedBy, duration, iterations, result}
//   GET /api/metrics  -> {servedBy, requestCount, uptimeSeconds, memoryUsageMB, timestamp}
package main

import (
	"encoding/json"
	"log"
	"math"
	"net/http"
	"os"
	"runtime"
	"strconv"
	"sync/atomic"
	"time"
)

// requestCount counts requests served by THIS instance only — per-instance, not global.
// Each request runs on its own goroutine, so we must use sync/atomic to avoid a data race.
var (
	requestCount int64
	startTime    = time.Now()
)

// hostname returns the container ID under Docker — used as a "fingerprint" to verify round-robin.
func hostname() string {
	h, _ := os.Hostname()
	return h
}

// writeJSON writes the payload as JSON with the proper Content-Type.
func writeJSON(w http.ResponseWriter, payload map[string]any) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	_ = json.NewEncoder(w).Encode(payload)
}

// statusHandler — health check: each node "signs" itself with its hostname.
func statusHandler(w http.ResponseWriter, _ *http.Request) {
	atomic.AddInt64(&requestCount, 1)
	host := hostname()
	log.Printf("Request handled by: %s", host)
	writeJSON(w, map[string]any{
		"status":    "ok",
		"servedBy":  host,
		"timestamp": time.Now().UTC().Format(time.RFC3339),
	})
}

// heavyHandler — CPU-bound task to prove the LB distributes heavy work too.
func heavyHandler(w http.ResponseWriter, r *http.Request) {
	// Read the load parameter (loop count), default 1_000_000.
	load, err := strconv.ParseInt(r.URL.Query().Get("load"), 10, 64)
	if err != nil || load <= 0 {
		load = 1_000_000
	}
	start := time.Now()
	var result float64
	for i := int64(0); i < load; i++ {
		result += math.Sqrt(float64(i)) * math.Atan(float64(i))
	}
	_ = result // result only forces real CPU work
	atomic.AddInt64(&requestCount, 1)
	writeJSON(w, map[string]any{
		"servedBy":   hostname(),
		"duration":   strconv.FormatInt(time.Since(start).Milliseconds(), 10) + "ms",
		"iterations": load,
		"result":     "completed",
	})
}

// metricsHandler — per-instance metrics: this node's own counter + memory.
func metricsHandler(w http.ResponseWriter, _ *http.Request) {
	atomic.AddInt64(&requestCount, 1)
	// HeapAlloc is the Go heap bytes currently in use — used to detect memory leaks.
	var m runtime.MemStats
	runtime.ReadMemStats(&m)
	memoryUsageMB := math.Round(float64(m.HeapAlloc)/1024/1024*100) / 100
	writeJSON(w, map[string]any{
		"servedBy":      hostname(),
		"requestCount":  atomic.LoadInt64(&requestCount),
		"uptimeSeconds": int64(time.Since(startTime).Seconds()),
		"memoryUsageMB": memoryUsageMB,
		"timestamp":     time.Now().UTC().Format(time.RFC3339),
	})
}

// main registers routes and starts the HTTP server on internal port 3000.
func main() {
	mux := http.NewServeMux()
	mux.HandleFunc("/api/status", statusHandler)
	mux.HandleFunc("/api/heavy", heavyHandler)
	mux.HandleFunc("/api/metrics", metricsHandler)

	// PORT may be overridden via env; default 3000 to match the nginx upstream.
	port := os.Getenv("PORT")
	if port == "" {
		port = "3000"
	}
	log.Printf("status-service (go) listening on :%s", port)
	if err := http.ListenAndServe(":"+port, mux); err != nil {
		log.Fatal(err)
	}
}
