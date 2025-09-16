package benchmark;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * 基础同步队列基准测试
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class BasicBenchmark {
    
    private SynchronousQueue<Integer> queue;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
    }

    @Benchmark
    public void putAndTake() throws InterruptedException {
        // 简单的put和take操作
        queue.put(1);
        queue.take();
    }
}
