package groovy.indy.performance

/**
 * Simple loops benchmark based on the original loops.groovy test.
 * This benchmark tests the overhead of closure invocation within loops,
 * which is a key indicator of indy performance.
 * 
 * The original test showed significant performance differences between
 * Groovy 3 (non-indy) and Groovy 4 (indy) due to the global SwitchPoint
 * guard mechanism.
 */
class LoopsBenchmark {
    
    static final int LOOP_COUNT = 1_000_000
    
    /**
     * Original benchmark: loop with list.each and toString()
     * This is the exact test from loops.groovy
     */
    static void loopWithEachAndToString() {
        for (int i = 0; i < LOOP_COUNT; i++) {
            [1].each { it.toString() }
        }
    }
    
    /**
     * Variant: simple each loop without toString
     */
    static void loopWithEachSimple() {
        for (int i = 0; i < LOOP_COUNT; i++) {
            [1].each { it }
        }
    }
    
    /**
     * Variant: loop with closure call
     */
    static void loopWithClosureCall() {
        Closure<?> c = { it.toString() }
        for (int i = 0; i < LOOP_COUNT; i++) {
            c.call(1)
        }
    }
    
    /**
     * Variant: loop with method call instead of closure
     */
    static void loopWithMethodCall() {
        for (int i = 0; i < LOOP_COUNT; i++) {
            doSomething(1)
        }
    }
    
    static String doSomething(Object o) {
        o.toString()
    }
    
    /**
     * Variant: nested loops with closures
     */
    static void nestedLoops() {
        int count = (int) Math.sqrt(LOOP_COUNT)
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < count; j++) {
                [i, j].each { it.toString() }
            }
        }
    }
    
    /**
     * Variant: loop with collect (creates new list each iteration)
     */
    static void loopWithCollect() {
        for (int i = 0; i < LOOP_COUNT; i++) {
            [1, 2, 3].collect { it * 2 }
        }
    }
    
    /**
     * Variant: loop with findAll
     */
    static void loopWithFindAll() {
        for (int i = 0; i < LOOP_COUNT; i++) {
            [1, 2, 3, 4, 5].findAll { it > 2 }
        }
    }
    
    static void main(String[] args) {
        BenchmarkUtils.printSystemInfo()
        
        println "Loop Count: ${LOOP_COUNT} iterations per benchmark"
        println ""
        
        List<BenchmarkResult> results = []
        
        // Run all benchmarks
        results << BenchmarkUtils.runBenchmark("Original: each + toString", 
            LoopsBenchmark.&loopWithEachAndToString)
        
        results << BenchmarkUtils.runBenchmark("Simple: each only", 
            LoopsBenchmark.&loopWithEachSimple)
        
        results << BenchmarkUtils.runBenchmark("Closure call", 
            LoopsBenchmark.&loopWithClosureCall)
        
        results << BenchmarkUtils.runBenchmark("Method call", 
            LoopsBenchmark.&loopWithMethodCall)
        
        results << BenchmarkUtils.runBenchmark("Nested loops", 
            LoopsBenchmark.&nestedLoops)
        
        results << BenchmarkUtils.runBenchmark("Loop with collect", 
            LoopsBenchmark.&loopWithCollect)
        
        results << BenchmarkUtils.runBenchmark("Loop with findAll", 
            LoopsBenchmark.&loopWithFindAll)
        
        // Print summary
        BenchmarkUtils.printSummary(results)
    }
}
