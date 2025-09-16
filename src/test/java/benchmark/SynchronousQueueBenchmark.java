import org.openjdk.jmh.annotations.*;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: SynchronousQueueBenchmark
 * @Author: LXC
 * @Description: 阻塞队列(带锁)基准测试
 * @Date: 2025/9/14 23:39
 */
@State(Scope.Group)
@BenchmarkMode(Mode.Throughput) // 以吞吐量为主要指标
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class SynchronousQueueBenchmark {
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
