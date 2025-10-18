package com.example.mqttdemo.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {
    
    @KafkaListener(topics = "iot-data", groupId = "iot-monitor-group")
    public void consumeMessage(String message) {
        // 在这里处理接收到的消息
        // 可以添加自己的业务逻辑，比如保存到数据库等
        System.out.println("Received message: " + message);
    }
}