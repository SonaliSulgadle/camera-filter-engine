package com.sonalisulgadle.camerafilterengine.monitoring

/**
 * Utility for measuring per-frame processing latency.
 *
 * Tracking frame processing time helps validate real-time performance and identify potential
 * bottlenecks as filter complexity increases.
 */
class PerformanceMonitor {
    fun start(): Long {
        return System.nanoTime()
    }

    fun end(startTime: Long): Double {
        val end = System.nanoTime()
        return (end - startTime) / 1_000_000.0
    }
}
