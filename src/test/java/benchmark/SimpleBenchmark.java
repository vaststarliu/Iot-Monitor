package benchmark;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * 简化的同步队列基准测试
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 2, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class SimpleBenchmark {
    
    private SynchronousQueue<Integer> queue;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
    }

    @Benchmark
    @Group("producer_consumer")
    @GroupThreads(1)
    public void producer() throws InterruptedException {
        queue.put(1);
    }

    @Benchmark
    @Group("producer_consumer")
    @GroupThreads(1)
    public Integer consumer() throws InterruptedException {
        return queue.take();
    }
}
