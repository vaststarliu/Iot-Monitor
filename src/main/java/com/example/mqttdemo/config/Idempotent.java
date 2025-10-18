package com.example.mqttdemo.config;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    // Header name that carries the idempotency key
    String header() default "Idempotency-Key";
    // TTL seconds for cache entry (optional override)
    long ttlSeconds() default -1;
}


