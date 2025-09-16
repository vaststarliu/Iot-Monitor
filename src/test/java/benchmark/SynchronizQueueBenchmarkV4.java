package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmarkV4
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试 - 简化版本，减少线程数量
 * @Date: 2025/9/14 23:39
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SynchronizQueueBenchmarkV4 {
    private SynchronousQueue<Integer> queue;
    private AtomicInteger counter;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
        counter = new AtomicInteger(0);
    }

    @Group("sync")
    @GroupThreads(1) // 1 个生产者线程
    @Benchmark
    public void put() throws InterruptedException {
        queue.put(counter.incrementAndGet());
    }

    @Group("sync")
    @GroupThreads(1) // 1 个消费者线程
    @Benchmark
    public Integer take() throws InterruptedException {
        return queue.take();
    }
}
