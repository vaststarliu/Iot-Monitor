package com.example.mqttdemo.web;

import com.example.mqttdemo.annotation.Idempotent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping(path = "/api/demo", produces = MediaType.APPLICATION_JSON_VALUE)
public class IdempotencyDemoController {
    private static final Logger log = LoggerFactory.getLogger(IdempotencyDemoController.class);
    private static final AtomicInteger EXEC_COUNTER = new AtomicInteger(0);

    @PostMapping(path = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Idempotent // default header: Idempotency-Key
    public Map<String, Object> create(@RequestBody(required = false) Map<String, Object> body) {
        int count = EXEC_COUNTER.incrementAndGet();
        log.info("Executing create handler, executionCount={}", count);

        Map<String, Object> resp = new HashMap<>();
        resp.put("executionCount", count);
        resp.put("timestamp", Instant.now().toString());
        resp.put("echo", body);
        return resp;
    }
}


