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
import java.util.UUID;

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
        // safe get request attributes - may be null in scheduled/message threads
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = null;
        if (attrs instanceof ServletRequestAttributes) {
            request = ((ServletRequestAttributes) attrs).getRequest();
        }

        // Delegate key generation to the keyGenerator for both web and non-web contexts
        key = idempotent.prefix() + this.keyGenerator.generateKey(request, method, point.getArgs());

        // 使用唯一 value 来表示锁的持有者，确保释放时不会删除别人的锁
        String lockValue = UUID.randomUUID().toString();
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(key, lockValue, idempotent.expireSeconds(), TimeUnit.SECONDS);

        if (Boolean.FALSE.equals(locked)) {
            throw new IdempotentException("重复请求，请稍后重试");
        }

        try {
            // 执行原方法
            return point.proceed();
        } catch (Exception e) {
            // 如果执行过程中出现异常，也尝试安全地释放锁（仅在 value 匹配时删除）
            releaseLockSafely(key, lockValue);
            throw e;
        } finally {
            // 正常路径也安全释放锁
            releaseLockSafely(key, lockValue);
        }
    }

    private void releaseLockSafely(String key, String value) {
        // Lua 脚本：只有当 key 的 value 与 ARGV[1] 相等时才删除
        String script = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";
        try {
            redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Long>) connection -> {
                byte[] keyBytes = redisTemplate.getStringSerializer().serialize(key);
                byte[] valueBytes = redisTemplate.getStringSerializer().serialize(value);
                Object res = connection.eval(script.getBytes(), org.springframework.data.redis.connection.ReturnType.INTEGER, 1, keyBytes, valueBytes);
                return (res instanceof Long) ? (Long) res : 0L;
            });
        } catch (Exception ex) {
            // 释放锁失败不要影响主流程，记录可在未来加入日志
        }
    }

    // key generation delegated to DefaultIdempotentKeyGenerator
}