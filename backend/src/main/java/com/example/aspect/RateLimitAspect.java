package com.example.aspect;

import com.example.annotation.RateLimit;
import com.example.dto.response.ApiResponse;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.Duration;

@Aspect
@Component
public class RateLimitAspect {

    private static final Logger log = LoggerFactory.getLogger(RateLimitAspect.class);

    private final RateLimiterRegistry rateLimiterRegistry;

    @Value("${resilience4j.ratelimiter.default.limit-for-period:100}")
    private int defaultLimit;

    @Value("${resilience4j.ratelimiter.default.limit-refresh-period:1s}")
    private Duration defaultRefreshPeriod;

    @Value("${resilience4j.ratelimiter.default.timeout-duration:500ms}")
    private Duration defaultTimeout;

    public RateLimitAspect(RateLimiterRegistry rateLimiterRegistry) {
        this.rateLimiterRegistry = rateLimiterRegistry;
    }

    @Around("@annotation(rateLimit)")
    public Object rateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String limiterName = rateLimit.name();
        RateLimiter rateLimiter;

        if (rateLimiterRegistry.getAllRateLimiterNames().contains(limiterName)) {
            rateLimiter = rateLimiterRegistry.rateLimiter(limiterName);
        } else {
            rateLimiter = createDynamicRateLimiter(rateLimit, limiterName);
        }

        if (rateLimiter.acquirePermission()) {
            log.debug("限流器[{}]请求通过，当前可用许可数：{}", limiterName, rateLimiter.reservePermission());
            return joinPoint.proceed();
        } else {
            log.warn("限流触发：限流器[{}]拒绝了请求，请求来自：{}",
                    limiterName,
                    joinPoint.getSignature().toShortString());
            return ApiResponse.error(429, "请求过于频繁，请稍后重试");
        }
    }

    private RateLimiter createDynamicRateLimiter(RateLimit rateLimit, String name) {
        int limit = rateLimit.limit();
        Duration refreshPeriod = parseDuration(rateLimit.refreshPeriod());

        log.info("动态创建限流器[{}]：limit={}, refreshPeriod={}", name, limit, refreshPeriod);

        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitForPeriod(limit)
                .limitRefreshPeriod(refreshPeriod)
                .timeoutDuration(defaultTimeout)
                .build();

        return rateLimiterRegistry.rateLimiter(name, config);
    }

    private Duration parseDuration(String duration) {
        if (duration == null || duration.isEmpty()) {
            return defaultRefreshPeriod;
        }
        try {
            return Duration.parse(duration);
        } catch (Exception e) {
            log.warn("无法解析限流时间周期[{}]，使用默认值：{}", duration, defaultRefreshPeriod);
            return defaultRefreshPeriod;
        }
    }

}