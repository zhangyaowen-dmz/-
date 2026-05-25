package com.example.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@ConditionalOnProperty(name = "microservice.enabled", havingValue = "true", matchIfMissing = false)
public class CircuitBreakerConfig {

    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerConfig.class);

    @Value("${resilience4j.circuitbreaker.default.failure-rate-threshold:50}")
    private float failureRateThreshold;

    @Value("${resilience4j.circuitbreaker.default.slow-call-rate-threshold:80}")
    private float slowCallRateThreshold;

    @Value("${resilience4j.circuitbreaker.default.slow-call-duration-threshold:2s}")
    private Duration slowCallDurationThreshold;

    @Value("${resilience4j.circuitbreaker.default.wait-duration-in-open-state:60s}")
    private Duration waitDurationInOpenState;

    @Value("${resilience4j.circuitbreaker.default.permitted-number-of-calls-in-half-open-state:10}")
    private int permittedNumberOfCallsInHalfOpenState;

    @Value("${resilience4j.circuitbreaker.default.sliding-window-type:COUNT_BASED}")
    private String slidingWindowType;

    @Value("${resilience4j.circuitbreaker.default.sliding-window-size:100}")
    private int slidingWindowSize;

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        CircuitBreakerConfig defaultConfig = CircuitBreakerConfig.custom()
                .failureRateThreshold(failureRateThreshold)
                .slowCallRateThreshold(slowCallRateThreshold)
                .slowCallDurationThreshold(slowCallDurationThreshold)
                .waitDurationInOpenState(waitDurationInOpenState)
                .permittedNumberOfCallsInHalfOpenState(permittedNumberOfCallsInHalfOpenState)
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.valueOf(slidingWindowType))
                .slidingWindowSize(slidingWindowSize)
                .build();

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(defaultConfig);

        log.info("熔断器配置已初始化：failureRateThreshold={}%, slowCallRateThreshold={}%, " +
                        "waitDurationInOpenState={}, slidingWindowSize={}",
                failureRateThreshold, slowCallRateThreshold, waitDurationInOpenState, slidingWindowSize);

        return registry;
    }

    @Bean
    public CircuitBreaker defaultCircuitBreaker(CircuitBreakerRegistry registry) {
        CircuitBreaker circuitBreaker = registry.circuitBreaker("default");
        log.info("创建默认熔断器实例：{}", circuitBreaker.getName());
        return circuitBreaker;
    }
}
