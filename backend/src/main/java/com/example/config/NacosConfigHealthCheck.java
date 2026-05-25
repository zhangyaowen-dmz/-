package com.example.config;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.context.refresh.ContextRefresher;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.lang.reflect.Field;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "spring.cloud.nacos.config.enabled", havingValue = "true", matchIfMissing = false)
public class NacosConfigHealthCheck {

    private static final Logger log = LoggerFactory.getLogger(NacosConfigHealthCheck.class);

    @Value("${spring.cloud.nacos.server-addr:localhost:8848}")
    private String serverAddr;

    @Value("${spring.cloud.nacos.username:nacos}")
    private String username;

    @Value("${spring.cloud.nacos.password:nacos}")
    private String password;

    @Value("${spring.cloud.nacos.config.namespace:}")
    private String namespace;

    @Value("${spring.cloud.nacos.config.group:DEFAULT_GROUP}")
    private String group;

    private final ApplicationContext applicationContext;
    private final ContextRefresher contextRefresher;

    private ConfigService configService;
    private boolean configCenterAvailable = false;
    private final Set<String> watchedConfigKeys = ConcurrentHashMap.newKeySet();

    public NacosConfigHealthCheck(ApplicationContext applicationContext, ContextRefresher contextRefresher) {
        this.applicationContext = applicationContext;
        this.contextRefresher = contextRefresher;
        initializeConfigService();
    }

    private void initializeConfigService() {
        try {
            Properties properties = new Properties();
            properties.put("serverAddr", serverAddr);
            properties.put("username", username);
            properties.put("password", password);
            if (namespace != null && !namespace.isEmpty()) {
                properties.put("namespace", namespace);
            }
            configService = NacosFactory.createConfigService(properties);
            configCenterAvailable = true;
            log.info("Nacos配置中心连接成功：serverAddr={}, namespace={}, group={}", 
                    serverAddr, namespace, group);
        } catch (NacosException e) {
            configCenterAvailable = false;
            log.warn("Nacos配置中心连接失败，将使用本地配置：{}", e.getMessage());
        }
    }

    @Bean
    public ConfigCenterHealthIndicator configCenterHealthIndicator() {
        return new ConfigCenterHealthIndicator();
    }

    public class ConfigCenterHealthIndicator {
        public boolean isAvailable() {
            return configCenterAvailable;
        }

        public String getServerAddr() {
            return serverAddr;
        }

        public String getStatus() {
            if (configService == null) {
                return "DISCONNECTED";
            }
            try {
                configService.getConfig("health-check", group, 5000);
                return "CONNECTED";
            } catch (NacosException e) {
                return "ERROR: " + e.getMessage();
            }
        }
    }

    @Scheduled(fixedDelay = 30000)
    public void healthCheck() {
        if (configService == null) {
            if (!configCenterAvailable) {
                initializeConfigService();
            }
            return;
        }

        try {
            configService.getConfig("health-check", group, 3000);
            if (!configCenterAvailable) {
                log.info("Nacos配置中心重新连接成功");
                configCenterAvailable = true;
            }
        } catch (NacosException e) {
            if (configCenterAvailable) {
                log.warn("Nacos配置中心连接异常：{}", e.getMessage());
                configCenterAvailable = false;
            }
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void refreshConfigs() {
        if (!configCenterAvailable) {
            return;
        }

        try {
            contextRefresher.refresh();
            log.debug("配置刷新完成");
        } catch (Exception e) {
            log.warn("配置刷新失败：{}", e.getMessage());
        }
    }

    public void watchConfig(String dataId) {
        if (configService == null || !configCenterAvailable) {
            log.warn("无法监听配置：配置中心未连接");
            return;
        }

        try {
            String content = configService.getConfig(dataId, group, 5000);
            watchedConfigKeys.add(dataId);
            log.info("开始监听配置：dataId={}, group={}, contentLength={}", 
                    dataId, group, content != null ? content.length() : 0);
        } catch (NacosException e) {
            log.error("监听配置失败：dataId={}, error={}", dataId, e.getMessage());
        }
    }

    public Set<String> getWatchedConfigKeys() {
        return watchedConfigKeys;
    }
}
