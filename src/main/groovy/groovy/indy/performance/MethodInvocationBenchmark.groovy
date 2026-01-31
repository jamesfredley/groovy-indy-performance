package groovy.indy.performance

/**
 * Method invocation benchmark based on GROOVY-10307.
 * 
 * This benchmark tests the overhead of dynamic method invocation in Groovy,
 * which is the core issue documented in GROOVY-10307 where Groovy 4 with indy
 * was found to be 2-3.5x slower than Groovy 3 without indy.
 * 
 * The key issues tested:
 * 1. Method dispatch overhead via invokedynamic
 * 2. Call site invalidation due to global SwitchPoint guard
 * 3. Monomorphic vs polymorphic call sites
 * 4. Method handle creation and caching
 */
class MethodInvocationBenchmark {
    
    static final int ITERATIONS = 1_000_000
    
    // Simple fields for method tests
    int instanceField = 42
    static int staticField = 100
    
    // Simple instance method
    int simpleMethod() {
        instanceField
    }
    
    // Method with parameters
    int methodWithParams(int a, int b) {
        a + b
    }
    
    // Method with object parameter
    String methodWithObject(Object obj) {
        obj.toString()
    }
    
    // Overloaded methods to test dispatch
    String overloaded(String s) { "String: $s" }
    String overloaded(Integer i) { "Integer: $i" }
    String overloaded(Object o) { "Object: $o" }
    
    // Static methods
    static int staticMethod() {
        staticField
    }
    
    static int staticMethodWithParams(int a, int b) {
        a + b
    }
    
    /**
     * Benchmark: Simple instance method calls
     */
    static void benchmarkSimpleMethodCalls() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += instance.simpleMethod()
        }
        // Prevent dead code elimination
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Method calls with parameters
     */
    static void benchmarkMethodWithParams() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += instance.methodWithParams(i, 1)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Method calls with object parameter
     */
    static void benchmarkMethodWithObject() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        for (int i = 0; i < ITERATIONS; i++) {
            instance.methodWithObject(i)
        }
    }
    
    /**
     * Benchmark: Static method calls
     */
    static void benchmarkStaticMethodCalls() {
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += staticMethod()
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Static method calls with parameters
     */
    static void benchmarkStaticMethodWithParams() {
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += staticMethodWithParams(i, 1)
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Monomorphic call site (same type every time)
     * This should be fast with proper indy optimization
     */
    static void benchmarkMonomorphicCallSite() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        String s = "test"
        for (int i = 0; i < ITERATIONS; i++) {
            instance.overloaded(s)
        }
    }
    
    /**
     * Benchmark: Polymorphic call site (different types)
     * This tests the call site cache effectiveness
     */
    static void benchmarkPolymorphicCallSite() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        Object[] args = ["string", 42, new Object(), "another", 100, [1, 2, 3]]
        
        for (int i = 0; i < ITERATIONS; i++) {
            instance.overloaded(args[i % args.length])
        }
    }
    
    /**
     * Benchmark: Method calls through interface
     */
    static void benchmarkInterfaceMethodCalls() {
        List<Integer> list = [1, 2, 3, 4, 5]
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += list.size()
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Method calls on dynamically typed variable
     */
    static void benchmarkDynamicTypedCalls() {
        def instance = new MethodInvocationBenchmark()
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += instance.simpleMethod()
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Getter/setter property access
     */
    static void benchmarkPropertyAccess() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            instance.instanceField = i
            sum += instance.instanceField
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: Method reference invocation
     */
    static void benchmarkMethodReference() {
        MethodInvocationBenchmark instance = new MethodInvocationBenchmark()
        def methodRef = instance.&simpleMethod
        int sum = 0
        for (int i = 0; i < ITERATIONS; i++) {
            sum += methodRef()
        }
        if (sum == 0) println "Unexpected"
    }
    
    /**
     * Benchmark: GString method call (tests dynamic method resolution)
     */
    static void benchmarkGStringMethodCall() {
        String base = "Hello"
        for (int i = 0; i < ITERATIONS; i++) {
            "${base}${i}".length()
        }
    }
    
    static void main(String[] args) {
        BenchmarkUtils.printSystemInfo()
        
        println "Iterations: ${ITERATIONS} per benchmark"
        println ""
        println "Testing method invocation patterns from GROOVY-10307..."
        println ""
        
        List<BenchmarkResult> results = []
        
        // Core method invocation benchmarks
        results << BenchmarkUtils.runBenchmark("Simple instance method", 
            MethodInvocationBenchmark.&benchmarkSimpleMethodCalls)
        
        results << BenchmarkUtils.runBenchmark("Method with parameters", 
            MethodInvocationBenchmark.&benchmarkMethodWithParams)
        
        results << BenchmarkUtils.runBenchmark("Method with object param", 
            MethodInvocationBenchmark.&benchmarkMethodWithObject)
        
        results << BenchmarkUtils.runBenchmark("Static method", 
            MethodInvocationBenchmark.&benchmarkStaticMethodCalls)
        
        results << BenchmarkUtils.runBenchmark("Static method with params", 
            MethodInvocationBenchmark.&benchmarkStaticMethodWithParams)
        
        // Call site type benchmarks
        results << BenchmarkUtils.runBenchmark("Monomorphic call site", 
            MethodInvocationBenchmark.&benchmarkMonomorphicCallSite)
        
        results << BenchmarkUtils.runBenchmark("Polymorphic call site", 
            MethodInvocationBenchmark.&benchmarkPolymorphicCallSite)
        
        // Advanced method invocation patterns
        results << BenchmarkUtils.runBenchmark("Interface method", 
            MethodInvocationBenchmark.&benchmarkInterfaceMethodCalls)
        
        results << BenchmarkUtils.runBenchmark("Dynamic typed calls", 
            MethodInvocationBenchmark.&benchmarkDynamicTypedCalls)
        
        results << BenchmarkUtils.runBenchmark("Property access", 
            MethodInvocationBenchmark.&benchmarkPropertyAccess)
        
        results << BenchmarkUtils.runBenchmark("Method reference", 
            MethodInvocationBenchmark.&benchmarkMethodReference)
        
        results << BenchmarkUtils.runBenchmark("GString method", 
            MethodInvocationBenchmark.&benchmarkGStringMethodCall)
        
        // Print summary
        BenchmarkUtils.printSummary(results)
    }
}
