package com.example.mqttdemo.config;

import com.google.common.cache.Cache;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

@Aspect
@Component
public class IdempotencyAspect {

    private final Cache<String, Object> idempotencyCache;

    public IdempotencyAspect(Cache<String, Object> idempotencyCache) {
        this.idempotencyCache = idempotencyCache;
    }

    @Around("@annotation(idem)")
    public Object around(ProceedingJoinPoint pjp, Idempotent idem) throws Throwable {
        HttpServletRequest request = currentRequest();
        if (request == null) {
            return pjp.proceed();
        }

        String headerName = Objects.requireNonNullElse(idem.header(), "Idempotency-Key");
        String key = request.getHeader(headerName);
        if (key == null || key.isEmpty()) {
            return pjp.proceed();
        }

        String cacheKey = buildCacheKey(request, key);

        Object cached = idempotencyCache.getIfPresent(cacheKey);
        if (cached != null) {
            // Return cached response
            return cached;
        }

        Object result = pjp.proceed();
        // Cache result (simple strategy). In production, serialize response body only.
        idempotencyCache.put(cacheKey, result);
        return result;
    }

    private HttpServletRequest currentRequest() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes sra) {
            return sra.getRequest();
        }
        return null;
    }

    private String buildCacheKey(HttpServletRequest request, String idemKey) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        return method + "|" + uri + "|" + (query == null ? "" : query) + "|" + idemKey;
    }
}


