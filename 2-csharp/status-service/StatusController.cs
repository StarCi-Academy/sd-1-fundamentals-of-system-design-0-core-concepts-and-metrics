using System.Diagnostics;
using Microsoft.AspNetCore.Mvc;

namespace StatusService;

// StatusController — 3 endpoints sharing the same contract as the TypeScript/Java/Go versions.
[ApiController]
[Route("api")]
public class StatusController : ControllerBase
{
    // _requestCount counts this instance's own requests; ASP.NET Core handles requests on a
// multi-threaded thread pool, so it must be incremented with Interlocked.Increment to avoid a race.
    private static int _requestCount;

    // _startTime to compute uptime; fixed for the process lifetime.
    private static readonly DateTime _startTime = DateTime.UtcNow;

    private readonly ILogger<StatusController> _logger;

    public StatusController(ILogger<StatusController> logger) => _logger = logger;

    // GetStatus — health check: the node signs itself with its hostname.
    [HttpGet("status")]
    public IActionResult GetStatus()
    {
        Interlocked.Increment(ref _requestCount);
        var hostname = Environment.MachineName;
        _logger.LogInformation("Request handled by: {Hostname}", hostname);
        return Ok(new
        {
            status = "ok",
            servedBy = hostname,
            timestamp = DateTime.UtcNow.ToString("o"),
        });
    }

    // RunHeavy — CPU-bound task to prove the LB distributes heavy work too.
    [HttpGet("heavy")]
    public IActionResult RunHeavy([FromQuery] long load = 1_000_000)
    {
        if (load <= 0)
        {
            load = 1_000_000;
        }
        var sw = Stopwatch.StartNew();
        double result = 0;
        for (long i = 0; i < load; i++)
        {
            result += Math.Sqrt(i) * Math.Atan(i);
        }
        sw.Stop();
        // consume result so the compiler keeps the loop
        _ = result;
        Interlocked.Increment(ref _requestCount);
        return Ok(new
        {
            servedBy = Environment.MachineName,
            duration = $"{sw.ElapsedMilliseconds}ms",
            iterations = load,
            result = "completed",
        });
    }

    // GetMetrics — per-instance metrics: this node's own counter + managed heap.
    [HttpGet("metrics")]
    public IActionResult GetMetrics()
    {
        Interlocked.Increment(ref _requestCount);
        // GC.GetTotalMemory(false): does not force a GC before measuring → reflects real pressure.
        var usedBytes = GC.GetTotalMemory(forceFullCollection: false);
        var memoryUsageMB = Math.Round(usedBytes / 1024.0 / 1024.0, 2);
        var uptimeSeconds = (long)(DateTime.UtcNow - _startTime).TotalSeconds;
        return Ok(new
        {
            servedBy = Environment.MachineName,
            requestCount = _requestCount,
            uptimeSeconds,
            memoryUsageMB,
            timestamp = DateTime.UtcNow.ToString("o"),
        });
    }
}
