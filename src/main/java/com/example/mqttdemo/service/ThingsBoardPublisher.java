package com.example.mqttdemo.service;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class ThingsBoardPublisher {

    private final Random random = new Random();

    @Value("${thingsboard.mqtt.broker}")
    private String broker;

    @Value("${thingsboard.mqtt.accessToken}")
    private String accessToken;

    private MqttClient client;

    @Scheduled(fixedRate = 5000)
    public void publishTelemetry() {
        try {
            if (client == null || !client.isConnected()) {
                client = new MqttClient(broker, "tb-producer-" + System.currentTimeMillis());
                MqttConnectOptions options = new MqttConnectOptions();
                options.setCleanSession(true);
                options.setUserName(accessToken);
                client.connect(options);
            }

            double temp = 20 + random.nextDouble() * 10;
            String payload = String.format("{\"temperature\": %.2f}", temp);
            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(1);
            client.publish("v1/devices/me/telemetry", message);
            System.out.println("Published to ThingsBoard: " + payload);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
