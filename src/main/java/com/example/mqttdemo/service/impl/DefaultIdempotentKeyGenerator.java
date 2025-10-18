package com.example.mqttdemo.service.impl;

import com.example.mqttdemo.service.IdempotentKeyGenerator;
import com.google.common.hash.Hashing;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Component
public class DefaultIdempotentKeyGenerator implements IdempotentKeyGenerator {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String generateKey(HttpServletRequest request, Method method, Object[] args) {
        String raw;

        if (request != null) {
            StringBuilder builder = new StringBuilder();
            // 添加请求URI
            builder.append(request.getRequestURI());
            // 添加请求方法
            builder.append(":");
            builder.append(request.getMethod());
            // 添加参数
            if (args != null && args.length > 0) {
                builder.append(":");
                builder.append(java.util.Arrays.toString(args));
            }
            raw = builder.toString();
        } else {
            // 非 Web 上下文：使用方法名 + 参数的 JSON 序列化，确保确定性
            Map<String, Object> payload = new HashMap<>();
            payload.put("method", method != null ? method.getName() : "unknown");
            payload.put("args", args);
            try {
                raw = MAPPER.writeValueAsString(payload);
            } catch (JsonProcessingException e) {
                // 回退到简单的拼接
                StringBuilder sb = new StringBuilder();
                sb.append(method != null ? method.getName() : "unknown");
                if (args != null && args.length > 0) {
                    sb.append(":");
                    sb.append(java.util.Arrays.toString(args));
                }
                raw = sb.toString();
            }
        }

    // 使用SHA-256生成哈希值，确保输入非空以通过静态校验
    java.util.Objects.requireNonNull(raw, "raw key source must not be null");
    java.nio.charset.Charset charset = java.util.Objects.requireNonNull(java.nio.charset.StandardCharsets.UTF_8);
    return Hashing.sha256()
        .hashString(raw, charset)
        .toString();
    }
}