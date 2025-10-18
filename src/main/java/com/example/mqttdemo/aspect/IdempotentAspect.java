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
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        
        // 获取方法签名
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        
        // 获取幂等注解
        Idempotent idempotent = method.getAnnotation(Idempotent.class);
        
        // 使用key生成器生成Redis键
        String key = idempotent.prefix() + this.keyGenerator.generateKey(request, method, point.getArgs());
        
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
}