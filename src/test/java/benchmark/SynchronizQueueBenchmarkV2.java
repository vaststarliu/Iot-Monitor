package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmarkV2
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试 - 使用CyclicBarrier控制线程同步
 * @Date: 2025/9/14 23:39
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SynchronizQueueBenchmarkV2 {
    private SynchronousQueue<Integer> queue;
    private CyclicBarrier barrier;
    private AtomicInteger counter;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
        barrier = new CyclicBarrier(8); // 8个线程：4个生产者 + 4个消费者
        counter = new AtomicInteger(0);
    }

    @Group("sync")
    @GroupThreads(4) // 4 个生产者线程
    @Benchmark
    public void put() throws Exception {
        // 等待所有线程准备就绪
        barrier.await();
        
        // 执行put操作
        queue.put(counter.incrementAndGet());
    }

    @Group("sync")
    @GroupThreads(4) // 4 个消费者线程
    @Benchmark
    public Integer take() throws Exception {
        // 等待所有线程准备就绪
        barrier.await();
        
        // 执行take操作
        return queue.take();
    }
}


