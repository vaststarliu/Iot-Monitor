package benchmark;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.SynchronizQueueBenchmarkAdvanced
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试 - 高级版本，使用真正的生产者-消费者模式
 * @Date: 2025/9/14 23:39
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 1, time = 100, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
public class SynchronizQueueBenchmarkAdvanced {
    private ArrayBlockingQueue<Integer> queue;
    private AtomicInteger counter;
    private AtomicLong operations;

    @Setup(Level.Iteration)
    public void setup() {
        queue = new ArrayBlockingQueue<>(10);
        counter = new AtomicInteger(0);
        operations = new AtomicLong(0);
    }

    @Benchmark
    @Group("producer_consumer")
    @GroupThreads(1)
    public void producer() throws InterruptedException {
        // 生产者：使用阻塞put，但配合消费者使用
        try {
            queue.put(counter.incrementAndGet());
            operations.incrementAndGet();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Benchmark
    @Group("producer_consumer")
    @GroupThreads(1)
    public Integer consumer() throws InterruptedException {
        // 消费者：使用阻塞take，配合生产者使用
        try {
            Integer result = queue.take();
            operations.incrementAndGet();
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    @Benchmark
    @Group("non_blocking")
    @GroupThreads(2)
    public boolean nonBlockingProducer() {
        // 非阻塞生产者
        boolean result = queue.offer(counter.incrementAndGet());
        if (result) {
            operations.incrementAndGet();
        }
        return result;
    }

    @Benchmark
    @Group("non_blocking")
    @GroupThreads(2)
    public Integer nonBlockingConsumer() {
        // 非阻塞消费者
        Integer result = queue.poll();
        if (result != null) {
            operations.incrementAndGet();
        }
        return result;
    }
}
