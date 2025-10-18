package com.example.mqttdemo.service;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

public interface IdempotentKeyGenerator {
    String generateKey(HttpServletRequest request, Method method, Object[] args);
}