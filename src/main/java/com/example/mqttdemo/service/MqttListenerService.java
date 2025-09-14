package com.example.mqttdemo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;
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
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 保存温度的 AtomicReference（Prometheus 会绑定这个对象）
    private final AtomicReference<Double> temperature = new AtomicReference<>(0.0);

    private final MeterRegistry meterRegistry;
    private MqttClient client;

    // MQTT 配置
    private final String brokerUrl = "tcp://localhost:1885"; // 对应 emqx 的 1885 端口
    private final String clientId = "springboot-consumer";
    private final String topic = "v1/devices/me/telemetry";
    private final String username = "admin";
    private final String password = "Vast314&Star159$";

    public MqttListenerService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // 注册 Prometheus Gauge，并绑定 temperature 引用
        Gauge.builder("device_temperature_celsius", temperature,
                        ref -> ref.get() == null ? 0.0 : ref.get())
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
                        JsonNode jsonNode = objectMapper.readTree(payload);
                        if (jsonNode.has("temperature")) {
                            double value = jsonNode.get("temperature").asDouble();
                            // 更新 AtomicReference
                            temperature.set(value);
                            log.info("Updated temperature gauge: {}", value);
                        }
                    } catch (Exception e) {
                        log.error("Failed to parse MQTT message payload", e);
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
}
