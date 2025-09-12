package com.example.mqttdemo.service;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class MqttPublisher {

    private final MqttClient mqttClient;
    private final Random random = new Random();

    public MqttPublisher(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
    }

    @Scheduled(fixedRate = 5000)
    public void publishTelemetry() {
        try {
            double temp = 20 + random.nextDouble() * 10;
            String payload = String.format("{\"temperature\": %.2f}", temp);
            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(1);
            mqttClient.publish("demo/telemetry", message);
            System.out.println("Published: " + payload);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
