package groovy.indy.performance

/**
 * Closure performance benchmark.
 * 
 * Tests various closure operations that are affected by invokedynamic
 * performance, including:
 * - Closure creation overhead
 * - Closure invocation patterns
 * - Closure delegation
 * - Method references as closures
 * - Currying and composition
 */
class ClosureBenchmark {
    
    static final int ITERATIONS = 1_000_000
    
    String instanceProperty = "instance"
    
    /**
     * Benchmark: Simple closure creation and invocation
     */
    static void benchmarkSimpleClosureCreation() {
        for (int i = 0; i < ITERATIONS; i++) {
            Closure c = { it * 2 }
            c(i)
        }
    }
    
    /**
     * Benchmark: Reuse same closure (no creation overhead)
     */
    static void benchmarkClosureReuse() {
        Closure c = { it * 2 }
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += c(i)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure with multiple parameters
     */
    static void benchmarkClosureMultiParams() {
        Closure c = { a, b, c -> a + b + c }
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += c(i, i + 1, i + 2)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure accessing local variable (captured variable)
     */
    static void benchmarkClosureWithCapture() {
        int captured = 100
        Closure c = { it + captured }
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += c(i)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure modifying captured variable
     */
    static void benchmarkClosureModifyCapture() {
        int counter = 0
        Closure c = { counter++ }
        for (int i = 0; i < ITERATIONS; i++) {
            c()
        }
        if (counter == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure with owner delegation
     */
    void benchmarkClosureDelegation() {
        Closure c = { instanceProperty.length() }
        c.delegate = this
        c.resolveStrategy = Closure.DELEGATE_FIRST
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += c()
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Nested closures
     */
    static void benchmarkNestedClosures() {
        Closure outer = { x ->
            Closure inner = { y -> x + y }
            inner(x)
        }
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += outer(i)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Method reference as closure
     */
    static void benchmarkMethodReference() {
        List<Integer> list = [1, 2, 3, 4, 5]
        Closure sizeRef = list.&size
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += sizeRef()
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Curried closure
     */
    static void benchmarkCurriedClosure() {
        Closure add = { a, b -> a + b }
        Closure addFive = add.curry(5)
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += addFive(i)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Right curried closure
     */
    static void benchmarkRightCurriedClosure() {
        Closure subtract = { a, b -> a - b }
        Closure subtractFive = subtract.rcurry(5)
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += subtractFive(i)
        }
        if (sum < Integer.MIN_VALUE / 2) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure composition (rightShift >>)
     */
    static void benchmarkClosureComposition() {
        Closure double_ = { it * 2 }
        Closure addOne = { it + 1 }
        Closure composed = double_ >> addOne
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += composed(i)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure as method parameter
     */
    static void benchmarkClosureAsParameter() {
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += applyOperation(i) { it * 2 }
        }
        if (sum == 0) println "Unexpected"
    }
    
    static int applyOperation(int value, Closure<Integer> operation) {
        operation(value)
    }
    
    /**
     * Benchmark: Closure with spread operator
     */
    static void benchmarkClosureSpread() {
        Closure sum3 = { a, b, c -> a + b + c }
        List<Integer> args = [1, 2, 3]
        
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += sum3(*args)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure call vs doCall
     */
    static void benchmarkClosureCallMethod() {
        Closure c = { it * 2 }
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += c.call(i)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Closure with trampoline (for recursion)
     */
    static void benchmarkClosureTrampoline() {
        Closure factorial
        factorial = { n, acc = 1G ->
            n <= 1 ? acc : factorial.trampoline(n - 1, n * acc)
        }.trampoline()
        
        // Smaller iteration count due to computation cost
        for (int i = 0; i < ITERATIONS / 100; i++) {
            factorial(20)
        }
    }
    
    /**
     * Benchmark: each with closure (common pattern)
     */
    static void benchmarkEachWithClosure() {
        List<Integer> list = (1..10).toList()
        int sum = 0
        for (int i = 0; i < ITERATIONS / 10; i++) {
            list.each { sum += it }
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: collect with closure
     */
    static void benchmarkCollectWithClosure() {
        List<Integer> list = (1..10).toList()
        for (int i = 0; i < ITERATIONS / 10; i++) {
            list.collect { it * 2 }
        }
    }
    
    /**
     * Benchmark: findAll with closure
     */
    static void benchmarkFindAllWithClosure() {
        List<Integer> list = (1..10).toList()
        for (int i = 0; i < ITERATIONS / 10; i++) {
            list.findAll { it > 5 }
        }
    }
    
    /**
     * Benchmark: inject/reduce with closure
     */
    static void benchmarkInjectWithClosure() {
        List<Integer> list = (1..10).toList()
        int sum = 0
        for (int i = 0; i < ITERATIONS / 10; i++) {
            sum += list.inject(0) { acc, val -> acc + val }
        }
        if (sum == 0) println "Unexpected"
    }
    
    static void main(String[] args) {
        BenchmarkUtils.printSystemInfo()
        
        println "Iterations: ${ITERATIONS} per benchmark (some adjusted for complexity)"
        println ""
        println "Testing closure patterns..."
        println ""
        
        ClosureBenchmark instance = new ClosureBenchmark()
        List<BenchmarkResult> results = []
        
        // Basic closure operations
        results << BenchmarkUtils.runBenchmark("Simple closure creation", 
            ClosureBenchmark.&benchmarkSimpleClosureCreation)
        
        results << BenchmarkUtils.runBenchmark("Closure reuse", 
            ClosureBenchmark.&benchmarkClosureReuse)
        
        results << BenchmarkUtils.runBenchmark("Multi-param closure", 
            ClosureBenchmark.&benchmarkClosureMultiParams)
        
        results << BenchmarkUtils.runBenchmark("Closure with capture", 
            ClosureBenchmark.&benchmarkClosureWithCapture)
        
        results << BenchmarkUtils.runBenchmark("Closure modify capture", 
            ClosureBenchmark.&benchmarkClosureModifyCapture)
        
        // Advanced closure patterns
        results << BenchmarkUtils.runBenchmark("Closure delegation", 
            instance.&benchmarkClosureDelegation)
        
        results << BenchmarkUtils.runBenchmark("Nested closures", 
            ClosureBenchmark.&benchmarkNestedClosures)
        
        results << BenchmarkUtils.runBenchmark("Method reference", 
            ClosureBenchmark.&benchmarkMethodReference)
        
        // Functional operations
        results << BenchmarkUtils.runBenchmark("Curried closure", 
            ClosureBenchmark.&benchmarkCurriedClosure)
        
        results << BenchmarkUtils.runBenchmark("Right curried closure", 
            ClosureBenchmark.&benchmarkRightCurriedClosure)
        
        results << BenchmarkUtils.runBenchmark("Closure composition", 
            ClosureBenchmark.&benchmarkClosureComposition)
        
        results << BenchmarkUtils.runBenchmark("Closure as parameter", 
            ClosureBenchmark.&benchmarkClosureAsParameter)
        
        results << BenchmarkUtils.runBenchmark("Closure spread", 
            ClosureBenchmark.&benchmarkClosureSpread)
        
        results << BenchmarkUtils.runBenchmark("Closure.call()", 
            ClosureBenchmark.&benchmarkClosureCallMethod)
        
        results << BenchmarkUtils.runBenchmark("Closure trampoline", 
            ClosureBenchmark.&benchmarkClosureTrampoline)
        
        // Collection operations with closures
        results << BenchmarkUtils.runBenchmark("each with closure", 
            ClosureBenchmark.&benchmarkEachWithClosure)
        
        results << BenchmarkUtils.runBenchmark("collect with closure", 
            ClosureBenchmark.&benchmarkCollectWithClosure)
        
        results << BenchmarkUtils.runBenchmark("findAll with closure", 
            ClosureBenchmark.&benchmarkFindAllWithClosure)
        
        results << BenchmarkUtils.runBenchmark("inject with closure", 
            ClosureBenchmark.&benchmarkInjectWithClosure)
        
        // Print summary
        BenchmarkUtils.printSummary(results)
    }
}
