package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmark
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试 - 使用CountDownLatch控制线程同步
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
    private CountDownLatch startLatch;
    private CountDownLatch endLatch;
    private AtomicInteger counter;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new SynchronousQueue<>();
        startLatch = new CountDownLatch(1);
        endLatch = new CountDownLatch(8); // 8个线程：4个生产者 + 4个消费者
        counter = new AtomicInteger(0);
    }

    @Group("sync")
    @GroupThreads(4) // 4 个生产者线程
    @Benchmark
    public void put() throws InterruptedException {
        try {
            // 等待所有线程准备就绪
            startLatch.await();
            
            // 执行put操作
            queue.put(counter.incrementAndGet());
        } finally {
            // 标记线程完成
            endLatch.countDown();
        }
    }

    @Group("sync")
    @GroupThreads(4) // 4 个消费者线程
    @Benchmark
    public Integer take() throws InterruptedException {
        try {
            // 等待所有线程准备就绪
            startLatch.await();
            
            // 执行take操作
            return queue.take();
        } finally {
            // 标记线程完成
            endLatch.countDown();
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        // 重置同步器
        startLatch = new CountDownLatch(1);
        endLatch = new CountDownLatch(8);
        counter.set(0);
        
        // 启动所有线程
        startLatch.countDown();
    }

    @TearDown(Level.Invocation)
    public void tearDownInvocation() throws InterruptedException {
        // 等待所有线程完成
        endLatch.await();
    }
}
