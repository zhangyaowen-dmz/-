package com.example.config;

import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class Resilience4jConfig {

    private static final Logger log = LoggerFactory.getLogger(Resilience4jConfig.class);

    @Value("${resilience4j.ratelimiter.default.limit-for-period:100}")
    private int limitForPeriod;

    @Value("${resilience4j.ratelimiter.default.limit-refresh-period:1s}")
    private Duration limitRefreshPeriod;

    @Value("${resilience4j.ratelimiter.default.timeout-duration:500ms}")
    private Duration timeoutDuration;

    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        RateLimiterConfig defaultConfig = RateLimiterConfig.custom()
                .limitForPeriod(limitForPeriod)
                .limitRefreshPeriod(limitRefreshPeriod)
                .timeoutDuration(timeoutDuration)
                .build();

        RateLimiterRegistry registry = RateLimiterRegistry.of(defaultConfig);

        log.info("Resilience4j限流配置已初始化：limitForPeriod={}, limitRefreshPeriod={}, timeoutDuration={}",
                limitForPeriod, limitRefreshPeriod, timeoutDuration);

        return registry;
    }
}