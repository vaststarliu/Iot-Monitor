package com.example.mqttdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;

@SpringBootApplication
@EnableScheduling
@EnableRetry
public class MqttDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(MqttDemoApplication.class, args);
    }
    
    @Autowired
    private HealthEndpoint healthEndpoint;

    @EventListener(ApplicationReadyEvent.class)
    public void checkHealth() {
        HealthComponent health = healthEndpoint.health();
        if (health.getStatus().getCode().equals("DOWN")) {
            System.err.println("警告：一个或多个必需的服务未正常运行！");
            System.err.println("健康检查详情：" + health.toString());
        } else {
            System.out.println("所有服务正常运行");
            System.out.println("应用程序已成功启动！");
        }
    }
}
