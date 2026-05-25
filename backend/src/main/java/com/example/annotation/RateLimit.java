package com.example.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    
    String name() default "default";
    
    int limit() default 100;
    
    String refreshPeriod() default "1s";
}