package com.example.aspect;

import com.example.annotation.Mock;
import com.example.config.MockConfig.MockGenerator;
import com.example.dto.response.ApiResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class MockAspect {

    private static final Logger logger = LoggerFactory.getLogger(MockAspect.class);

    private final MockGenerator mockGenerator;

    @Value("${mock.enabled:false}")
    private boolean mockEnabled;

    public MockAspect(MockGenerator mockGenerator) {
        this.mockGenerator = mockGenerator;
    }

    @Around("@annotation(mock)")
    public Object mockResponse(ProceedingJoinPoint joinPoint, Mock mock) throws Throwable {
        if (!mockEnabled) {
            return joinPoint.proceed();
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Class<?> returnType = signature.getReturnType();
        
        logger.info("[MOCK] Mocking response for: {}", signature.getName());

        Object mockData = mockGenerator.generateMock(returnType);
        
        if (mockData instanceof ApiResponse) {
            return mockData;
        }
        
        try {
            return ApiResponse.success(mockData);
        } catch (Exception e) {
            logger.error("[MOCK] Failed to generate mock response", e);
            return joinPoint.proceed();
        }
    }
}