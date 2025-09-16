package benchmark;

import org.openjdk.jmh.annotations.*;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 改进的同步队列基准测试 - 使用非阻塞方法避免死锁
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 2, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 2, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class ImprovedSynchronousQueueBenchmark {
    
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
    public boolean isEmptyBenchmark() {
        // 测试isEmpty方法
        return queue.isEmpty();
    }

    @Benchmark
    public int remainingCapacityBenchmark() {
        // 测试remainingCapacity方法
        return queue.remainingCapacity();
    }

    @Benchmark
    @Group("producer_consumer")
    @GroupThreads(1)
    public boolean producer() {
        // 生产者线程
        return queue.offer(counter.incrementAndGet());
    }

    @Benchmark
    @Group("producer_consumer")
    @GroupThreads(1)
    public Integer consumer() {
        // 消费者线程
        return queue.poll();
    }
}
