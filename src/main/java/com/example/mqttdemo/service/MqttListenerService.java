package com.example.mqttdemo.service;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.eclipse.paho.client.mqttv3.*;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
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
public class MqttListenerService implements MqttCallback{

    private final MeterRegistry meterRegistry;

    // 必须是字段，volatile 确保多线程可见性
    private volatile double currentTemperature = 0.0;

    public MqttListenerService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // 绑定 Gauge 到字段
        Gauge.builder("device_temperature_celsius", this, MqttListenerService::getCurrentTemperature)
                .description("Temperature reported from MQTT device")
                .register(meterRegistry);

        connectAndSubscribe();
    }

    public double getCurrentTemperature() {
        return currentTemperature;
    }

    private void connectAndSubscribe() {
        try {
            MqttClient client = new MqttClient("tcp://localhost:1883", "springboot-producer", new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setUserName("admin");         // EMQX 用户
            options.setPassword("Vast314&Star159$".toCharArray());
            client.setCallback(this);
            client.connect(options);

            client.subscribe("v1/devices/me/telemetry");
            System.out.println("已连接到 MQTT Broker 并订阅主题");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        String payload = new String(message.getPayload());
        System.out.println("收到MQTT消息: " + payload);

        try {
            // 例如设备发送 {"temperature": 26.7}
            if (payload.contains("temperature")) {
                String num = payload.replaceAll("[^0-9.]", "");
                currentTemperature = Double.parseDouble(num);
                System.out.println("更新温度指标: " + currentTemperature);
            }
        } catch (Exception e) {
            System.err.println("解析温度失败: " + e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.out.println("MQTT 连接丢失: " + cause.getMessage());
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {}
}
