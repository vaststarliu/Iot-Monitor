package benchmark;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.TimeUnit;

/**
 * 简单的测试基准
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SimpleTestBenchmark {
    
    private int counter = 0;

    @Benchmark
    public int simpleIncrement() {
        return ++counter;
    }
}
