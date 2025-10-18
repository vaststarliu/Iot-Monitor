package com.example.mqttdemo.aspect;

import com.example.mqttdemo.annotation.Idempotent;
import com.example.mqttdemo.exception.IdempotentException;
import com.example.mqttdemo.service.IdempotentKeyGenerator;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class IdempotentAspect {

    private final RedisTemplate<String, String> redisTemplate;
    private final IdempotentKeyGenerator keyGenerator;

    public IdempotentAspect(RedisTemplate<String, String> redisTemplate, IdempotentKeyGenerator keyGenerator) {
        this.redisTemplate = redisTemplate;
        this.keyGenerator = keyGenerator;
    }

    @Around("@annotation(com.example.mqttdemo.annotation.Idempotent)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 获取幂等注解
        Idempotent idempotent = method.getAnnotation(Idempotent.class);

        String key;
        if (idempotent.requiresWebContext()) {
            // 尝试获取当前请求属性；在非 Web 线程中可能为 null
            RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
            if (attrs instanceof ServletRequestAttributes) {
                HttpServletRequest request = ((ServletRequestAttributes) attrs).getRequest();
                key = idempotent.prefix() + this.keyGenerator.generateKey(request, method, point.getArgs());
            } else {
                // 无可用的 HttpServletRequest，回退到基于方法名和参数的 key（适用于调度/消息线程）
                key = idempotent.prefix() + method.getName() + ":" + generateKeyFromArgs(point.getArgs());
            }
        } else {
            // 对于非Web上下文，使用方法名和参数生成key
            key = idempotent.prefix() + method.getName() + ":" + generateKeyFromArgs(point.getArgs());
        }

        // 尝试在Redis中设置键
        Boolean isAbsent = redisTemplate.opsForValue().setIfAbsent(key, "1", idempotent.expireSeconds(), TimeUnit.SECONDS);

        if (Boolean.FALSE.equals(isAbsent)) {
            throw new IdempotentException("重复请求，请稍后重试");
        }

        try {
            // 执行原方法
            return point.proceed();
        } catch (Exception e) {
            // 如果执行过程中出现异常，删除幂等键
            redisTemplate.delete(key);
            throw e;
        }
    }

    private String generateKeyFromArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "noargs";
        }
        StringBuilder sb = new StringBuilder();
        for (Object arg : args) {
            if (arg != null) {
                sb.append(arg.toString()).append(":");
            }
        }
        return sb.toString();
    }
}