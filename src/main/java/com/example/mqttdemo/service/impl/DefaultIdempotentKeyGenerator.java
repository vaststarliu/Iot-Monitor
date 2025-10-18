package com.example.mqttdemo.service.impl;

import com.example.mqttdemo.service.IdempotentKeyGenerator;
import com.google.common.hash.Hashing;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Component
public class DefaultIdempotentKeyGenerator implements IdempotentKeyGenerator {
    
    @Override
    public String generateKey(HttpServletRequest request, Method method, Object[] args) {
        StringBuilder builder = new StringBuilder();
        // 添加请求URI
        builder.append(request.getRequestURI());
        // 添加请求方法
        builder.append(":");
        builder.append(request.getMethod());
        // 添加参数
        if (args != null && args.length > 0) {
            builder.append(":");
            builder.append(Arrays.toString(args));
        }
        
        // 使用SHA-256生成哈希值
        return Hashing.sha256()
                .hashString(builder.toString(), StandardCharsets.UTF_8)
                .toString();
    }
}