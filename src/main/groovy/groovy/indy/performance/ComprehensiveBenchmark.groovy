package groovy.indy.performance

/**
 * Comprehensive benchmark suite that runs all benchmarks and provides
 * a complete performance profile of Groovy's invokedynamic implementation.
 * 
 * This suite is designed to compare:
 * - Different Groovy versions (3.x vs 4.x)
 * - Indy vs non-indy compilation
 * - Optimized vs non-optimized Groovy builds
 * - Different indy configuration parameters
 * 
 * Based on issues GROOVY-10307 and GROOVY-11842.
 */
class ComprehensiveBenchmark {
    
    static final int QUICK_ITERATIONS = 100_000
    static final int STANDARD_ITERATIONS = 500_000
    
    /**
     * Quick representative benchmarks for fast comparison
     */
    static List<BenchmarkResult> runQuickBenchmarks() {
        println ""
        println "=" * 70
        println "QUICK BENCHMARKS (representative subset)"
        println "=" * 70
        println ""
        
        List<BenchmarkResult> results = []
        
        // Loop benchmark
        results << BenchmarkUtils.runBenchmark("Loop with each", {
            for (int i = 0; i < QUICK_ITERATIONS; i++) {
                [1].each { it.toString() }
            }
        }, 3, 5)
        
        // Method invocation
        def instance = new MethodInvocationBenchmark()
        results << BenchmarkUtils.runBenchmark("Method invocation", {
            int sum = 0
            for (int i = 0; i < QUICK_ITERATIONS; i++) {
                sum += instance.simpleMethod()
            }
        }, 3, 5)
        
        // Closure
        Closure c = { it * 2 }
        results << BenchmarkUtils.runBenchmark("Closure call", {
            int sum = 0
            for (int i = 0; i < QUICK_ITERATIONS; i++) {
                sum += c(i)
            }
        }, 3, 5)
        
        // Property access
        results << BenchmarkUtils.runBenchmark("Property access", {
            for (int i = 0; i < QUICK_ITERATIONS; i++) {
                instance.instanceField = i
                instance.instanceField
            }
        }, 3, 5)
        
        // GString
        results << BenchmarkUtils.runBenchmark("GString creation", {
            String base = "Hello"
            for (int i = 0; i < QUICK_ITERATIONS; i++) {
                "${base}${i}".length()
            }
        }, 3, 5)
        
        results
    }
    
    /**
     * Full benchmark suite with all patterns
     */
    static List<BenchmarkResult> runFullBenchmarks() {
        println ""
        println "=" * 70
        println "FULL BENCHMARKS"
        println "=" * 70
        println ""
        
        List<BenchmarkResult> results = []
        
        // ===== LOOP BENCHMARKS =====
        println "--- Loop Benchmarks ---"
        
        results << BenchmarkUtils.runBenchmark("Loop: each + toString", {
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                [1].each { it.toString() }
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Loop: collect", {
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                [1, 2, 3].collect { it * 2 }
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Loop: findAll", {
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                [1, 2, 3, 4, 5].findAll { it > 2 }
            }
        })
        
        // ===== METHOD INVOCATION BENCHMARKS =====
        println ""
        println "--- Method Invocation Benchmarks ---"
        
        def instance = new MethodInvocationBenchmark()
        
        results << BenchmarkUtils.runBenchmark("Method: simple instance", {
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                sum += instance.simpleMethod()
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Method: with params", {
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                sum += instance.methodWithParams(i, 1)
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Method: static", {
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                sum += MethodInvocationBenchmark.staticMethod()
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Method: polymorphic", {
            Object[] args = ["string", 42, new Object()]
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                instance.overloaded(args[i % args.length])
            }
        })
        
        // ===== CLOSURE BENCHMARKS =====
        println ""
        println "--- Closure Benchmarks ---"
        
        results << BenchmarkUtils.runBenchmark("Closure: creation + call", {
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                Closure c = { it * 2 }
                c(i)
            }
        })
        
        Closure reusedClosure = { it * 2 }
        results << BenchmarkUtils.runBenchmark("Closure: reused", {
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                sum += reusedClosure(i)
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Closure: nested", {
            Closure outer = { x ->
                Closure inner = { y -> x + y }
                inner(x)
            }
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                sum += outer(i)
            }
        })
        
        Closure add = { a, b -> a + b }
        Closure curried = add.curry(5)
        results << BenchmarkUtils.runBenchmark("Closure: curried", {
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                sum += curried(i)
            }
        })
        
        // ===== PROPERTY ACCESS BENCHMARKS =====
        println ""
        println "--- Property Access Benchmarks ---"
        
        results << BenchmarkUtils.runBenchmark("Property: read/write", {
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                instance.instanceField = i
                instance.instanceField
            }
        })
        
        // ===== COLLECTION OPERATION BENCHMARKS =====
        println ""
        println "--- Collection Operation Benchmarks ---"
        
        List<Integer> list = (1..100).toList()
        
        results << BenchmarkUtils.runBenchmark("Collection: each", {
            int sum = 0
            for (int i = 0; i < STANDARD_ITERATIONS / 10; i++) {
                list.each { sum += it }
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Collection: collect", {
            for (int i = 0; i < STANDARD_ITERATIONS / 10; i++) {
                list.collect { it * 2 }
            }
        })
        
        results << BenchmarkUtils.runBenchmark("Collection: inject", {
            for (int i = 0; i < STANDARD_ITERATIONS / 10; i++) {
                list.inject(0) { acc, val -> acc + val }
            }
        })
        
        // ===== GSTRING BENCHMARKS =====
        println ""
        println "--- GString Benchmarks ---"
        
        results << BenchmarkUtils.runBenchmark("GString: simple", {
            String base = "Hello"
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                "${base}${i}".length()
            }
        })
        
        results << BenchmarkUtils.runBenchmark("GString: multi-value", {
            String a = "A"
            String b = "B"
            for (int i = 0; i < STANDARD_ITERATIONS; i++) {
                "${a}-${i}-${b}".toUpperCase()
            }
        })
        
        results
    }
    
    /**
     * Stress test for call site invalidation
     * This tests the global SwitchPoint guard issue from GROOVY-10307
     */
    static void runCallSiteInvalidationTest() {
        println ""
        println "=" * 70
        println "CALL SITE INVALIDATION STRESS TEST"
        println "=" * 70
        println ""
        println "This test checks the impact of metaclass changes on call site performance."
        println "In unoptimized Groovy 4, metaclass changes invalidate ALL call sites globally."
        println ""
        
        // Baseline without metaclass changes
        BenchmarkResult baseline = BenchmarkUtils.runBenchmark("Baseline (no metaclass changes)", {
            int sum = 0
            for (int i = 0; i < 500_000; i++) {
                sum += [1].size()
            }
        })
        
        // With periodic metaclass changes
        BenchmarkResult withChanges = BenchmarkUtils.runBenchmark("With metaclass changes", {
            int sum = 0
            for (int i = 0; i < 500_000; i++) {
                sum += [1].size()
                if (i % 10_000 == 0) {
                    // This triggers call site invalidation in Groovy 4 indy
                    String.metaClass.dummy = { -> "dummy" }
                }
            }
        })
        
        double ratio = withChanges.avgNanos / baseline.avgNanos
        println "Performance ratio (with changes / baseline): ${String.format('%.2f', ratio)}x"
        println ""
        if (ratio > 2.0) {
            println "WARNING: Significant performance degradation detected!"
            println "This indicates the global SwitchPoint guard is active."
        } else {
            println "Good: Metaclass changes have minimal impact on performance."
        }
    }
    
    /**
     * Main entry point
     */
    static void main(String[] args) {
        BenchmarkUtils.printSystemInfo()
        
        boolean quickMode = args.contains('--quick') || args.contains('-q')
        boolean skipInvalidation = args.contains('--skip-invalidation')
        
        println "Mode: ${quickMode ? 'Quick' : 'Full'}"
        println ""
        
        List<BenchmarkResult> results
        
        if (quickMode) {
            results = runQuickBenchmarks()
        } else {
            results = runFullBenchmarks()
        }
        
        BenchmarkUtils.printSummary(results)
        
        if (!skipInvalidation) {
            runCallSiteInvalidationTest()
        }
        
        println ""
        println "=" * 70
        println "BENCHMARK COMPLETE"
        println "=" * 70
        println ""
        println "To compare with different Groovy versions:"
        println "  ./gradlew runBenchmark -PgroovyVersion=4.0.24"
        println "  ./gradlew runBenchmark -PgroovyVersion=4.0.25-SNAPSHOT"
        println ""
        println "To adjust indy parameters:"
        println "  ./gradlew runBenchmark -Dgroovy.indy.optimize.threshold=200"
        println "  ./gradlew runBenchmark -Dgroovy.indy.fallback.threshold=200"
        println "  ./gradlew runBenchmark -Dgroovy.indy.callsite.cache.size=8"
        println ""
    }
}
