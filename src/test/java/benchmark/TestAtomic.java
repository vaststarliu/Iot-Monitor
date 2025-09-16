package benchmark;

import org.junit.Test;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @ProjectName: iot-monitor
 * @Package: PACKAGE_NAME
 * @ClassName: benchmark.TestAtomic
 * @Author: LXC
 * @Description: 原子类测试
 * @Date: 2025/9/13 17:18
 */
public class TestAtomic {

    private final AtomicInteger temperature = new AtomicInteger(10);


    @Test
    public void testAtomicFuction(){
        System.out.printf("当前温度为：%d\n",temperature.get());
    }

    @Test
    public void testCollection(){
        SynchronousQueue<Object> objects = new SynchronousQueue<>();
    }
}
