package com.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class NacosConfigValidator implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    private static final Logger log = LoggerFactory.getLogger(NacosConfigValidator.class);

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        ConfigurableEnvironment environment = event.getEnvironment();
        
        boolean nacosConfigEnabled = environment.getProperty("spring.cloud.nacos.config.enabled", Boolean.class, false);
        
        if (nacosConfigEnabled) {
            validateNacosConfig(environment);
        }
    }

    private void validateNacosConfig(ConfigurableEnvironment environment) {
        String serverAddr = environment.getProperty("spring.cloud.nacos.server-addr");
        String username = environment.getProperty("spring.cloud.nacos.username", "nacos");
        String group = environment.getProperty("spring.cloud.nacos.config.group", "DEFAULT_GROUP");

        log.info("=== Nacos配置中心配置验证 ===");
        log.info("启用状态: enabled=true");
        log.info("服务器地址: {}", serverAddr);
        log.info("用户名: {}", username);
        log.info("配置分组: {}", group);

        if (serverAddr == null || serverAddr.isEmpty()) {
            log.error("Nacos配置中心配置错误：server-addr不能为空");
            throw new IllegalStateException("Nacos server-addr must be configured");
        }

        if (serverAddr.contains("${")) {
            log.warn("Nacos配置中心使用环境变量占位符，请确保环境变量已正确设置");
        }

        String namespace = environment.getProperty("spring.cloud.nacos.config.namespace");
        if (namespace != null && !namespace.isEmpty()) {
            log.info("命名空间: {}", namespace);
        }

        String profile = environment.getProperty("spring.profiles.active", "default");
        log.info("当前环境: {}", profile);
        log.info("==============================");
    }
}
