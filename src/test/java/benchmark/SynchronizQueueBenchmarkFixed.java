package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmarkFixed
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试 - 修复版本，使用超时机制避免死锁
 * @Date: 2025/9/14 23:39
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SynchronizQueueBenchmarkFixed {
    private SynchronousQueue<Integer> queue;
    private AtomicInteger counter;
    private AtomicBoolean ready;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
        counter = new AtomicInteger(0);
        ready = new AtomicBoolean(false);
    }

    @Group("sync")
    @GroupThreads(2) // 2 个生产者线程
    @Benchmark
    public boolean put() throws InterruptedException {
        // 使用超时的put操作，避免无限阻塞
        return queue.offer(counter.incrementAndGet(), 1, TimeUnit.MILLISECONDS);
    }

    @Group("sync")
    @GroupThreads(2) // 2 个消费者线程
    @Benchmark
    public Integer take() throws InterruptedException {
        // 使用超时的take操作，避免无限阻塞
        return queue.poll(1, TimeUnit.MILLISECONDS);
    }
}
