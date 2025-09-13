package com.example.mqttdemo.config;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

/**
 * @ProjectName: iot-monitor
 * @Package: com.example.mqttdemo.config
 * @ClassName: MetricsConfig
 * @Author: LXC
 * @Description: Promethus指标配置
 * @Date: 2025/9/13 10:35
 */
@Configuration
public class MetricsConfig {

    public static volatile double temperature = 0.0;

    public MetricsConfig(MeterRegistry registry) {
        Gauge.builder("device_temperature_celsius", () -> temperature)
                .description("Temperature reported from MQTT device")
                .register(registry);
    }
}
