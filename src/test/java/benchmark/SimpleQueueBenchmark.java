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
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SimpleQueueBenchmark {
    
    private SynchronousQueue<Integer> queue;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
    }

    @Benchmark
    @Group("queue")
    @GroupThreads(1)
    public void producer() throws InterruptedException {
        queue.put(1);
    }

    @Benchmark
    @Group("queue")
    @GroupThreads(1)
    public Integer consumer() throws InterruptedException {
        return queue.take();
    }
}
