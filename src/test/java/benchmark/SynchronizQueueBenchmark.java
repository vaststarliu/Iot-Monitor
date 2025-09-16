package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmark
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试
 * @Date: 2025/9/14 23:39
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SynchronizQueueBenchmark {
    private SynchronousQueue<Integer> queue;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
    }

    @Group("sync")
    @GroupThreads(4) // 4 个生产者线程
    @Benchmark
    public void put() throws InterruptedException {
        queue.put(1);
    }

    @Group("sync")
    @GroupThreads(4) // 4 个消费者线程
    @Benchmark
    public Integer take() throws InterruptedException {
        return queue.take();
    }
}
