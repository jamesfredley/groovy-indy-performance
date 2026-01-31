package groovy.indy.performance

import groovy.transform.CompileStatic

/**
 * Utility class for performance benchmarking of Groovy indy optimizations.
 * Provides timing, warmup, and reporting utilities.
 */
@CompileStatic
class BenchmarkUtils {
    
    static final int DEFAULT_WARMUP_ITERATIONS = 5
    static final int DEFAULT_BENCHMARK_ITERATIONS = 10
    
    /**
     * Print system and Groovy version information
     */
    static void printSystemInfo() {
        println "=" * 70
        println "Groovy Indy Performance Benchmark"
        println "=" * 70
        println "Groovy Version: ${GroovySystem.version}"
        println "Java Version: ${System.getProperty('java.version')}"
        println "Java Vendor: ${System.getProperty('java.vendor')}"
        println "Java VM: ${System.getProperty('java.vm.name')} ${System.getProperty('java.vm.version')}"
        println "OS: ${System.getProperty('os.name')} ${System.getProperty('os.version')}"
        println "Available Processors: ${Runtime.runtime.availableProcessors()}"
        println "Max Memory: ${Runtime.runtime.maxMemory() / 1024 / 1024} MB"
        println ""
        
        // Print indy-related system properties
        println "Indy Configuration:"
        boolean foundIndyProps = false
        Properties props = System.getProperties()
        for (String key : props.stringPropertyNames()) {
            if (key.startsWith('groovy.indy')) {
                println "  ${key} = ${props.getProperty(key)}"
                foundIndyProps = true
            }
        }
        if (!foundIndyProps) {
            println "  (using defaults)"
        }
        println "=" * 70
        println ""
    }
    
    /**
     * Run a warmup phase before benchmarking
     */
    static void warmup(String name, int iterations, Closure<?> operation) {
        println "Warming up '${name}'..."
        iterations.times {
            operation.call()
        }
        // Force GC after warmup
        System.gc()
        Thread.sleep(100)
        println "Warmup complete."
        println ""
    }
    
    /**
     * Benchmark a single operation and return timing results
     */
    static BenchmarkResult benchmark(String name, int iterations, Closure<?> operation) {
        println "Benchmarking '${name}' (${iterations} iterations)..."
        
        long[] times = new long[iterations]
        
        iterations.times { int i ->
            long start = System.nanoTime()
            operation.call()
            long end = System.nanoTime()
            times[i] = end - start
        }
        
        // Calculate statistics
        long total = 0
        long min = Long.MAX_VALUE
        long max = Long.MIN_VALUE
        
        for (long time : times) {
            total += time
            if (time < min) min = time
            if (time > max) max = time
        }
        
        double avg = total / (double) iterations
        
        // Calculate standard deviation
        double sumSquaredDiff = 0
        for (long time : times) {
            double diff = time - avg
            sumSquaredDiff += diff * diff
        }
        double stdDev = Math.sqrt(sumSquaredDiff / iterations)
        
        new BenchmarkResult(
            name: name,
            iterations: iterations,
            totalNanos: total,
            avgNanos: avg,
            minNanos: min,
            maxNanos: max,
            stdDevNanos: stdDev,
            allTimes: times
        )
    }
    
    /**
     * Format nanoseconds to a human-readable string
     */
    static String formatNanos(double nanos) {
        if (nanos < 1_000) {
            return String.format("%.2f ns", nanos)
        } else if (nanos < 1_000_000) {
            return String.format("%.2f us", nanos / 1_000)
        } else if (nanos < 1_000_000_000) {
            return String.format("%.2f ms", nanos / 1_000_000)
        } else {
            return String.format("%.2f s", nanos / 1_000_000_000)
        }
    }
    
    /**
     * Print a summary table of multiple benchmark results
     */
    static void printSummary(List<BenchmarkResult> results) {
        println ""
        println "=" * 70
        println "BENCHMARK SUMMARY"
        println "=" * 70
        println String.format("%-30s %12s %12s %12s", "Benchmark", "Avg", "Min", "Std Dev")
        println "-" * 70
        
        for (BenchmarkResult result : results) {
            println String.format("%-30s %12s %12s %12s",
                result.name,
                formatNanos(result.avgNanos),
                formatNanos(result.minNanos),
                formatNanos(result.stdDevNanos)
            )
        }
        println "=" * 70
    }
    
    /**
     * Run a complete benchmark with warmup and multiple iterations
     */
    static BenchmarkResult runBenchmark(String name, Closure<?> operation, 
                                         int warmupIterations = DEFAULT_WARMUP_ITERATIONS,
                                         int benchmarkIterations = DEFAULT_BENCHMARK_ITERATIONS) {
        warmup(name, warmupIterations, operation)
        BenchmarkResult result = benchmark(name, benchmarkIterations, operation)
        result.printResult()
        result
    }
}

/**
 * Holds the results of a benchmark run
 */
@CompileStatic
class BenchmarkResult {
    String name
    int iterations
    long totalNanos
    double avgNanos
    long minNanos
    long maxNanos
    double stdDevNanos
    long[] allTimes
    
    void printResult() {
        println ""
        println "Results for '${name}':"
        println "  Iterations: ${iterations}"
        println "  Total time: ${BenchmarkUtils.formatNanos(totalNanos)}"
        println "  Average:    ${BenchmarkUtils.formatNanos(avgNanos)}"
        println "  Min:        ${BenchmarkUtils.formatNanos(minNanos)}"
        println "  Max:        ${BenchmarkUtils.formatNanos(maxNanos)}"
        println "  Std Dev:    ${BenchmarkUtils.formatNanos(stdDevNanos)}"
        println ""
    }
}
