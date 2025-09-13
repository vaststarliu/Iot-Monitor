package com.example.mqttdemo.service;

import com.google.common.util.concurrent.AtomicDouble;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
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

    private final AtomicReference<Double> temperature = new AtomicReference<>(10.34);
    private final MeterRegistry meterRegistry;
    private MqttClient client;

    // MQTT 配置
    private final String brokerUrl = "tcp://localhost:1885";
    private final String clientId = "springboot-consumer";
    private final String topic = "v1/devices/me/telemetry";
    private final String username = "admin";
    private final String password = "Public";

    public MqttListenerService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // 注册 Prometheus 指标
        Gauge.builder("device_temperature_celsius", temperature, ref -> ref.get())
                .description("Device temperature in Celsius")
                .register(meterRegistry);

        log.info("初始化温度 = {}", temperature.get());

        // 定时随机更新温度
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            double newValue = 15 + Math.random() * 10;
            temperature.set(newValue);
            log.info("定时温度更新 = {}", newValue);
        }, 0, 5, TimeUnit.SECONDS);
    }

    @PostConstruct
    public void connectAndSubscribe() {
        try {
            client = new MqttClient(brokerUrl, clientId, new MemoryPersistence());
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
                        Double value = parseTemperature(payload);
                        if (value != null) {
                            temperature.set(value);
                            log.info("Updated temperature gauge from MQTT: {}", value);
                        }
                    } catch (Exception e) {
                        log.error("Failed to parse temperature: {}", e.getMessage(), e);
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // 不需要实现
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
                log.info("MQTT client disconnected");
            }
        } catch (MqttException e) {
            log.error("Error disconnecting MQTT client", e);
        }
    }

    private Double parseTemperature(String payload) {
        if (payload.contains("temperature")) {
            String s = payload.replaceAll("[^0-9.]", "");
            return Double.parseDouble(s);
        }
        return null;
    }
}
