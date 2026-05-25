package com.example.controller;

import com.example.annotation.RateLimit;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @Value("${microservice.enabled:false}")
    private boolean microserviceEnabled;

    @RateLimit(name = "default")
    @GetMapping("/list")
    public String list() {
        return "Demo list";
    }

    @RateLimit(name = "login")
    @PostMapping("/login-attempt")
    public String loginAttempt() {
        return "Login attempt recorded";
    }

    @RateLimit(name = "sensitive", limit = 5, refreshPeriod = "30s")
    @PostMapping("/sensitive-action")
    public String sensitiveAction() {
        return "Sensitive action executed";
    }

    @RateLimit(name = "custom-api", limit = 200, refreshPeriod = "1m")
    @GetMapping("/custom-limit")
    public String customLimit() {
        return "Custom rate limit applied";
    }

    @CircuitBreaker(name = "default", fallbackMethod = "fallback")
    @GetMapping("/circuit-demo")
    public String circuitDemo() {
        return "Circuit breaker demo";
    }

    public String fallback(Exception e) {
        return "Service temporarily unavailable";
    }

    @GetMapping("/status")
    public String getMicroserviceStatus() {
        return microserviceEnabled ? "Microservice mode enabled" : "Standalone mode";
    }
}
