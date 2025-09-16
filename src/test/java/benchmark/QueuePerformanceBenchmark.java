package benchmark;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 队列性能基准测试 - 使用非阻塞方式
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 2, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 2, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class QueuePerformanceBenchmark {
    
    private SynchronousQueue<Integer> queue;
    private AtomicInteger counter;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
        counter = new AtomicInteger(0);
    }

    @Benchmark
    public boolean offerBenchmark() {
        // 使用非阻塞的offer方法
        return queue.offer(counter.incrementAndGet());
    }

    @Benchmark
    public Integer pollBenchmark() {
        // 使用非阻塞的poll方法
        return queue.poll();
    }

    @Benchmark
    public int sizeBenchmark() {
        // 测试size方法（SynchronousQueue的size总是0）
        return queue.size();
    }
}
