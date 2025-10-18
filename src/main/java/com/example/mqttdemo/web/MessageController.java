package com.example.mqttdemo.web;

import com.example.mqttdemo.annotation.Idempotent;
import com.example.mqttdemo.service.KafkaProducerService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final KafkaProducerService kafkaProducerService;

    public MessageController(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    @PostMapping("/messages")
    @Idempotent(prefix = "message:", expireSeconds = 60)
    public String sendMessage(@RequestBody String message) {
        // 通过Kafka发送消息，实现流量削峰
        kafkaProducerService.sendMessage(message);
        return "Message sent successfully";
    }
}