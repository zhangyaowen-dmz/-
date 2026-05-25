package com.example.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.example.annotation.OperationLog;
import com.example.entity.OperationLogEntity;
import com.example.mapper.OperationLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    public OperationLogAspect(OperationLogMapper operationLogMapper, ObjectMapper objectMapper) {
        this.operationLogMapper = operationLogMapper;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(operationLog)")
    public Object logOperation(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        HttpServletRequest request = getRequest();
        OperationLogEntity logEntity = new OperationLogEntity();
        
        logEntity.setTraceId(MDC.get("traceId"));
        logEntity.setModule(operationLog.module());
        logEntity.setOperation(operationLog.operation());
        logEntity.setDescription(operationLog.description());
        
        if (request != null) {
            logEntity.setRequestMethod(request.getMethod());
            logEntity.setRequestUrl(request.getRequestURI());
            logEntity.setIpAddress(getClientIp(request));
            logEntity.setUserAgent(request.getHeader("User-Agent"));
        }
        
        try {
            Long userId = null;
            String username = null;
            if (StpUtil.isLogin()) {
                userId = StpUtil.getLoginIdAsLong();
                username = StpUtil.getLoginIdAsString();
            }
            logEntity.setUserId(userId);
            logEntity.setUsername(username);
            
            Object[] args = joinPoint.getArgs();
            if (args.length > 0) {
                try {
                    String params = objectMapper.writeValueAsString(args);
                    logEntity.setRequestParams(truncate(params, 2000));
                } catch (Exception e) {
                    logEntity.setRequestParams("[无法序列化]");
                }
            }
            
            Object result = joinPoint.proceed();
            
            logEntity.setStatus(200);
            try {
                String response = objectMapper.writeValueAsString(result);
                logEntity.setResponseData(truncate(response, 2000));
            } catch (Exception e) {
                logEntity.setResponseData("[无法序列化]");
            }
            
            return result;
        } catch (Throwable e) {
            logEntity.setStatus(500);
            logEntity.setErrorMessage(truncate(e.getMessage(), 500));
            throw e;
        } finally {
            logEntity.setDuration(System.currentTimeMillis() - startTime);
            logEntity.setCreatedAt(LocalDateTime.now());
            
            try {
                operationLogMapper.insert(logEntity);
            } catch (Exception e) {
                logger.error("保存操作日志失败", e);
            }
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String truncate(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
}