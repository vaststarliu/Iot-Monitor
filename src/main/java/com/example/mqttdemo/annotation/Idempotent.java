package com.example.mqttdemo.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    /**
     * 幂等Key的前缀
     */
    String prefix() default "idempotent:";
    
    /**
     * 过期时间（秒）
     */
    int expireSeconds() default 60;
    
    /**
     * 是否要求在Web请求上下文中
     */
    boolean requiresWebContext() default true;
}