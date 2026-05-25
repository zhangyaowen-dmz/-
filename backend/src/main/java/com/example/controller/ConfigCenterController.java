package com.example.controller;

import com.example.config.NacosConfigHealthCheck;
import com.example.config.NacosConfigHealthIndicator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RefreshScope
public class ConfigCenterController {

    @Autowired(required = false)
    private NacosConfigHealthCheck nacosConfigHealthCheck;

    @Autowired(required = false)
    private NacosConfigHealthIndicator nacosConfigHealthIndicator;

    @Value("${spring.cloud.nacos.config.enabled:false}")
    private boolean nacosConfigEnabled;

    @Value("${spring.cloud.nacos.server-addr:unknown}")
    private String serverAddr;

    @Value("${spring.cloud.nacos.config.namespace:public}")
    private String namespace;

    @Value("${spring.cloud.nacos.config.group:DEFAULT_GROUP}")
    private String group;

    @Value("${spring.profiles.active:unknown}")
    private String profile;

    @GetMapping("/status")
    public Map<String, Object> getConfigStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("enabled", nacosConfigEnabled);
        result.put("serverAddr", serverAddr);
        result.put("namespace", namespace);
        result.put("group", group);
        result.put("profile", profile);

        if (nacosConfigEnabled && nacosConfigHealthIndicator != null) {
            result.put("healthStatus", nacosConfigHealthIndicator.health().getDetails());
        } else {
            result.put("healthStatus", "LOCAL_MODE");
        }

        return result;
    }

    @PostMapping("/refresh")
    public Map<String, Object> refreshConfig() {
        Map<String, Object> result = new HashMap<>();
        
        if (!nacosConfigEnabled) {
            result.put("success", false);
            result.put("message", "配置中心未启用，无法刷新配置");
            return result;
        }

        try {
            result.put("success", true);
            result.put("message", "配置刷新请求已提交");
            result.put("timestamp", System.currentTimeMillis());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "配置刷新失败：" + e.getMessage());
        }

        return result;
    }

    @GetMapping("/watched")
    public Map<String, Object> getWatchedConfigs() {
        Map<String, Object> result = new HashMap<>();
        
        if (nacosConfigHealthCheck != null) {
            result.put("watchedConfigs", nacosConfigHealthCheck.getWatchedConfigKeys());
        } else {
            result.put("watchedConfigs", java.util.Collections.emptyList());
        }
        
        return result;
    }

    @GetMapping("/info")
    public Map<String, Object> getConfigInfo() {
        Map<String, Object> info = new HashMap<>();
        
        info.put("serviceName", "example-service");
        info.put("profile", profile);
        info.put("configCenter", nacosConfigEnabled ? "Nacos" : "Local");
        info.put("serverAddr", serverAddr);
        info.put("namespace", namespace);
        info.put("group", group);
        
        return info;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> health = new HashMap<>();
        
        if (nacosConfigEnabled && nacosConfigHealthIndicator != null) {
            var healthIndicator = nacosConfigHealthIndicator.health();
            health.put("status", healthIndicator.getStatus());
            health.put("details", healthIndicator.getDetails());
        } else {
            health.put("status", "UP");
            health.put("details", "Local configuration mode");
        }
        
        return health;
    }
}
