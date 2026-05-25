package com.example.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConfigValidator {

    private static final Logger logger = LoggerFactory.getLogger(ConfigValidator.class);

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:}")
    private String datasourceUsername;

    @Value("${spring.datasource.password:}")
    private String datasourcePassword;

    @Value("${spring.data.redis.host:}")
    private String redisHost;

    @Value("${spring.data.redis.port:}")
    private String redisPort;

    @Value("${minio.endpoint:}")
    private String minioEndpoint;

    @Value("${minio.access-key:}")
    private String minioAccessKey;

    @Value("${minio.secret-key:}")
    private String minioSecretKey;

    @PostConstruct
    public void validate() {
        List<String> errors = new ArrayList<>();

        if (isEmpty(datasourceUrl)) {
            errors.add("数据库URL未配置 (spring.datasource.url)");
        }
        if (isEmpty(datasourceUsername)) {
            errors.add("数据库用户名未配置 (spring.datasource.username)");
        }
        if (isEmpty(datasourcePassword)) {
            errors.add("数据库密码未配置 (spring.datasource.password)");
        }

        if (isEmpty(redisHost)) {
            errors.add("Redis主机未配置 (spring.data.redis.host)");
        }
        if (isEmpty(redisPort)) {
            errors.add("Redis端口未配置 (spring.data.redis.port)");
        }

        if (errors.isEmpty()) {
            logger.info("✅ 所有必需配置项校验通过");
        } else {
            logger.error("❌ 配置校验失败:");
            errors.forEach(error -> logger.error("  - {}", error));
            throw new IllegalStateException("配置校验失败，请检查以下配置项:\n" + String.join("\n", errors));
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty() || value.equals("${");
    }
}