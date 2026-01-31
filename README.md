# Groovy Indy Performance Benchmarks

Performance benchmark suite for testing Groovy's invokedynamic (indy) implementation, specifically designed to measure improvements related to [GROOVY-10307](https://issues.apache.org/jira/browse/GROOVY-10307) and [GROOVY-11842](https://issues.apache.org/jira/browse/GROOVY-11842).

## Background

Groovy 4's invokedynamic implementation has a global SwitchPoint guard that causes ALL call sites to invalidate when ANY metaclass changes. This results in 2-3.5x slower performance compared to Groovy 3 (non-indy) in many scenarios.

## Requirements

- Java 17+
- Gradle 8.5+ (wrapper included)

## Quick Start

```bash
# Show current configuration
./gradlew showConfig

# Run all benchmarks
./gradlew runAllBenchmarks

# Run individual benchmarks
./gradlew runLoops              # Simple loop benchmarks
./gradlew runMethodBenchmark    # Method invocation patterns
./gradlew runClosureBenchmark   # Closure performance
./gradlew runBenchmark          # Comprehensive suite with call site invalidation test
```

## Testing Different Groovy Versions

```bash
# Test with a specific released version
./gradlew runAllBenchmarks -PgroovyVersion=4.0.24

# Test with a locally published SNAPSHOT (from maven local)
./gradlew runAllBenchmarks -PgroovyVersion=4.0.25-SNAPSHOT

# Disable indy compilation for comparison
./gradlew runAllBenchmarks -PuseIndy=false
```

## Indy Tuning Parameters

Test with different invokedynamic configuration (from GROOVY-10307 comments):

```bash
# Optimization threshold (default: 10000)
# When threshold reaches, update the target method of the call site for better performance
./gradlew runBenchmark -Dgroovy.indy.optimize.threshold=200

# Call site cache size (default: 4, was 16)
# Limit the PIC (Polymorphic Inline Cache) size
./gradlew runBenchmark -Dgroovy.indy.callsite.cache.size=4

# Combine multiple parameters
./gradlew runBenchmark \
  -Dgroovy.indy.optimize.threshold=200 \
  -Dgroovy.indy.callsite.cache.size=4
```

## Benchmark Descriptions

### LoopsBenchmark
Based on the original `loops.groovy` test. Tests closure invocation within loops - a key indicator of indy performance.

- `each + toString` - Original test pattern
- `collect`, `findAll` - Collection operations
- Nested loops, closure calls, method calls

### MethodInvocationBenchmark
Tests method dispatch overhead (core issue in GROOVY-10307):

- Simple instance/static method calls
- Methods with parameters
- Monomorphic vs polymorphic call sites
- Interface method calls
- Property access
- Method references

### ClosureBenchmark
Tests closure creation and invocation patterns:

- Closure creation overhead
- Captured variables
- Delegation
- Currying and composition
- Collection operations (each, collect, findAll, inject)

### ComprehensiveBenchmark
Combined benchmark suite with:

- Representative tests from all categories
- **Call site invalidation stress test** - Measures the impact of metaclass changes on performance

## Sample Output

```
======================================================================
BENCHMARK SUMMARY
======================================================================
Benchmark                               Avg          Min      Std Dev
----------------------------------------------------------------------
Loop: each + toString              31.26 ms     24.36 ms      7.93 ms
Method: simple instance             8.85 ms      6.77 ms      2.54 ms
Method: polymorphic                  1.86 s       1.83 s     23.77 ms
Closure: reused                    19.06 ms     16.17 ms      2.59 ms
======================================================================

======================================================================
CALL SITE INVALIDATION STRESS TEST
======================================================================
Baseline (no metaclass changes):    7.42 ms
With metaclass changes:           429.72 ms
Performance ratio: 57.92x

WARNING: Significant performance degradation detected!
This indicates the global SwitchPoint guard is active.
```

## Testing Optimized Groovy Builds

1. Build and publish optimized Groovy to maven local:
   ```bash
   cd /path/to/groovy
   ./gradlew publishToMavenLocal -PgroovyVersion=4.0.25-SNAPSHOT
   ```

2. Run benchmarks with the optimized version:
   ```bash
   ./gradlew runAllBenchmarks -PgroovyVersion=4.0.25-SNAPSHOT
   ```

3. Compare results with the baseline:
   ```bash
   ./gradlew runAllBenchmarks -PgroovyVersion=4.0.24
   ```

## Key Metrics to Watch

- **Polymorphic call site performance** - Should improve significantly with call site cache
- **Call site invalidation ratio** - Should be close to 1.0x with SwitchPoint guard disabled
- **Curried closure performance** - Indicates method handle creation overhead
- **GString method calls** - Tests dynamic method resolution

## Related Issues

- [GROOVY-10307](https://issues.apache.org/jira/browse/GROOVY-10307) - Groovy 4 runtime performance on average 2.4x slower than Groovy 3
- [GROOVY-11842](https://issues.apache.org/jira/browse/GROOVY-11842) - Invokedynamic first invocation optimization
