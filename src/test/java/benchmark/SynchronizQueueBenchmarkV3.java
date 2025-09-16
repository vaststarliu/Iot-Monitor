package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmarkV3
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试 - 使用Semaphore控制线程同步
 * @Date: 2025/9/14 23:39
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SynchronizQueueBenchmarkV3 {
    private ArrayBlockingQueue<Integer> queue;
    private Semaphore producerSemaphore;
    private Semaphore consumerSemaphore;
    private AtomicInteger counter;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new ArrayBlockingQueue<Integer>(10);
        producerSemaphore = new Semaphore(4); // 4个生产者许可
        consumerSemaphore = new Semaphore(4); // 4个消费者许可
        counter = new AtomicInteger(0);
    }

    @Group("sync")
    @GroupThreads(4) // 4 个生产者线程
    @Benchmark
    public void put() throws InterruptedException {
        try {
            // 获取生产者许可
            producerSemaphore.acquire();
            
            // 执行put操作
            queue.put(counter.incrementAndGet());
        } finally {
            // 释放消费者许可，让消费者可以工作
            consumerSemaphore.release();
        }
    }

    @Group("sync")
    @GroupThreads(4) // 4 个消费者线程
    @Benchmark
    public Integer take() throws InterruptedException {
        try {
            // 获取消费者许可
            consumerSemaphore.acquire();
            
            // 执行take操作
            return queue.take();
        } finally {
            // 释放生产者许可，让生产者可以工作
            producerSemaphore.release();
        }
    }
}
