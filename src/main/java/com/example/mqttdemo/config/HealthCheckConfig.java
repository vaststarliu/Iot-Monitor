package com.example.mqttdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.beans.factory.annotation.Autowired;

@Configuration
public class HealthCheckConfig {

    @Autowired(required = false)
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired(required = false)
    private RedisTemplate<String, String> redisTemplate;

    @Autowired(required = false)
    private MqttClient mqttClient;

    @Bean
    public HealthIndicator kafkaHealthIndicator() {
        return () -> {
            if (kafkaTemplate != null) {
                try {
                        kafkaTemplate.getMessageConverter();
                    return Health.up().withDetail("kafka", "Kafka is available").build();
                } catch (Exception e) {
                    return Health.down().withDetail("kafka", "Kafka is not available - " + e.getMessage()).build();
                }
            }
            return Health.unknown().withDetail("kafka", "Kafka template is not configured").build();
        };
    }

    @Bean
    public HealthIndicator redisHealthIndicator() {
        return () -> {
            if (redisTemplate != null) {
                try {
                    redisTemplate.getConnectionFactory().getConnection().close();
                    return Health.up().withDetail("redis", "Redis is available").build();
                } catch (Exception e) {
                    return Health.down().withDetail("redis", "Redis is not available - " + e.getMessage()).build();
                }
            }
            return Health.unknown().withDetail("redis", "Redis template is not configured").build();
        };
    }

    @Bean
    public HealthIndicator mqttHealthIndicator() {
        return () -> {
            if (mqttClient != null) {
                try {
                    if (mqttClient.isConnected()) {
                        return Health.up().withDetail("mqtt", "MQTT broker is available").build();
                    } else {
                        return Health.down().withDetail("mqtt", "MQTT broker is not connected").build();
                    }
                } catch (Exception e) {
                    return Health.down().withDetail("mqtt", "MQTT health check failed - " + e.getMessage()).build();
                }
            }
            return Health.unknown().withDetail("mqtt", "MQTT client is not configured").build();
        };
    }
}