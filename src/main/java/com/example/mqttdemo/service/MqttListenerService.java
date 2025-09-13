package com.example.mqttdemo.service;

import com.google.common.util.concurrent.AtomicDouble;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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

    private final AtomicDouble temperatureGauge = new AtomicDouble(0.0);

    private final MeterRegistry meterRegistry;
    private MqttClient client;

    // 从配置文件里读取 MQTT 相关参数
    private final String brokerUrl = "tcp://localhost:1883";
    private final String clientId = "springboot-consumer";
    private final String topic = "v1/devices/me/telemetry";
    private final String username = "admin";
    private final String password = "Vast314&Star159$";

    public MqttListenerService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // 注册 Prometheus 指标
        Gauge.builder("device_temperature_celsius", temperatureGauge, AtomicDouble::get)
                .description("Device temperature in Celsius")
                .register(meterRegistry);
    }

    @PostConstruct
    public void connectAndSubscribe() {
        try {
            client = new MqttClient(brokerUrl, clientId, null);
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setUserName(username);
            options.setPassword(password.toCharArray());
            options.setAutomaticReconnect(true);
            options.setConnectionTimeout(10);

            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.error("MQTT connection lost: {}", cause.getMessage());
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                    log.info("Received message, topic={}, payload={}", topic, payload);

                    try {
                        // 假设设备上报 JSON，例如 {"temperature": 26.3}
                        double value = parseTemperature(payload);
                        temperatureGauge.set(value);
                        log.info("Updated temperature gauge: {}", value);
                    } catch (Exception e) {
                        log.error("Failed to parse temperature: {}", e.getMessage());
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // 不需要实现（仅订阅）
                }
            });

            client.connect(options);
            client.subscribe(topic);
            log.info("MQTT connected and subscribed to topic {}", topic);

        } catch (Exception e) {
            log.error("Failed to connect/subscribe MQTT: {}", e.getMessage(), e);
        }
    }

    @PreDestroy
    public void disconnect() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect();
                client.close();
            }
        } catch (MqttException e) {
            log.error("Error disconnecting MQTT client", e);
        }
    }

    /**
     * 简单解析 JSON 获取温度
     */
    private double parseTemperature(String payload) {
        // 这里为了简单，只是找出 "temperature" 的值
        if (payload.contains("temperature")) {
            String s = payload.replaceAll("[^0-9.]", "");
            return Double.parseDouble(s);
        }
        return 0.0;
    }
}
