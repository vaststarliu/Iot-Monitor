package com.example.mqttdemo.service;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @ProjectName: iot-monitor
 * @Package: com.example.mqttdemo.service
 * @ClassName: TemperatureMetricService
 * @Author: LXC
 * @Description: 温度监控指标
 * @Date: 2025/9/12 22:50
 */
@Service
public class TemperatureMetricService {
    private final AtomicInteger temperature = new AtomicInteger(0);
    private final MeterRegistry meterRegistry;

    public TemperatureMetricService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @PostConstruct
    public void init() {
        // 注册温度指标
        meterRegistry.gauge("device_temperature_celsius", temperature);
    }

    public void updateTemperature(int temp) {
        temperature.set(temp);
    }
}
