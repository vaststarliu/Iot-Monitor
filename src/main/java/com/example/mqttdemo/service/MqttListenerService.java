package com.example.mqttdemo.service;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @ProjectName: iot-monitor
 * @Package: com.example.mqttdemo.service
 * @ClassName: MqttListenerService
 * @Author: LXC
 * @Description: 消息监听器
 * @Date: 2025/9/12 22:51
 */
@Service
public class MqttListenerService {
    private static final Logger log = LoggerFactory.getLogger(MqttListenerService.class);

    // MQTT 配置
    private static final String MQTT_BROKER = "tcp://localhost:1883";
    private static final String MQTT_CLIENT_ID = "springboot-consumer";
    private static final String MQTT_TOPIC = "v1/devices/me/telemetry";
    private static final String MQTT_USERNAME = "admin";
    private static final String MQTT_PASSWORD = "Vast314&Star159$";

    private MqttClient client;

    // 保存温度值的引用
    private final AtomicReference<Double> temperature = new AtomicReference<>(21.76);

    public MqttListenerService(MeterRegistry meterRegistry) {
        // 注册 Micrometer Gauge，绑定到 temperature
        Gauge.builder("device_temperature_celsius", temperature, AtomicReference::get)
                .description("Temperature reported from MQTT device")
                .register(meterRegistry);
        log.info("Micrometer Gauge device_temperature_celsius 已注册");
    }


    @PostConstruct
    public void init() {
        try {
            Thread.sleep(3000); // 延迟 3 秒再连接 MQTT
            client = new MqttClient(MQTT_BROKER, MQTT_CLIENT_ID, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            if (MQTT_USERNAME != null && !MQTT_USERNAME.isEmpty()) {
                options.setUserName(MQTT_USERNAME);
            }
            if (MQTT_PASSWORD != null && !MQTT_PASSWORD.isEmpty()) {
                options.setPassword(MQTT_PASSWORD.toCharArray());
            }
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.error("MQTT connection lost", cause);
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    try {
                        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                        log.info("收到消息: topic={}, payload={}", topic, payload);

                        double value = extractTemperature(payload);
                        temperature.set(value); // ✅ 更新 Micrometer Gauge
                        log.info("更新指标 device_temperature_celsius = {}", value);
                    } catch (Exception e) {
                        log.error("处理 MQTT 消息异常", e);
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // 本服务是订阅者，不需要处理
                }
            });

            client.connect(options);
            client.subscribe(MQTT_TOPIC);
            log.info("MQTT 连接成功并订阅主题: {}", MQTT_TOPIC);

        } catch (Exception e) {
            log.error("MQTT 初始化失败", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                client.close();
            }
        } catch (Exception e) {
            log.error("MQTT 关闭异常", e);
        }
    }

    /**
     * 简单 JSON 解析 {"temperature":25.6}
     */
    private double extractTemperature(String payload) {
        try {
            String valueStr = payload.replaceAll("[^0-9.]", "");
            return Double.parseDouble(valueStr);
        } catch (Exception e) {
            log.error("解析温度失败: {}", payload, e);
            return 0.0;
        }
    }
}
