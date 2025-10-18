package com.example.mqttdemo.service;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Random;

import com.example.mqttdemo.annotation.Idempotent;

@Service
public class MqttPublisher {
    @Value("${mqtt.broker}")
    private String broker;

    @Value("${mqtt.clientId}")
    private String clientId;

    @Value("${mqtt.username}")
    private String username;

    @Value("${mqtt.password}")
    private String password;

    @Value("${mqtt.topic}")
    private String topic;

    private final MqttClient mqttClient;
    private final Random random = new Random();

    public MqttPublisher(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
    }

    @Scheduled(fixedRate = 5000)
    // 调度任务不依赖 HTTP 请求上下文，且希望按周期执行，设置短的过期时间以避免被长时间阻塞
    @Idempotent(expireSeconds = 1, requiresWebContext = false)
    public void publishTelemetry() {
        try {
            double temp = 20 + random.nextDouble() * 10;
            String payload = String.format("{\"temperature\": %.2f}", temp);
            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(1);
            mqttClient.publish(topic, message);
            System.out.println("Published: " + payload);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
