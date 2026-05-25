package com.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@Component("nacosConfigHealth")
@RefreshScope
public class NacosConfigHealthIndicator implements HealthIndicator {

    @Value("${spring.cloud.nacos.config.enabled:false}")
    private boolean nacosConfigEnabled;

    @Value("${spring.cloud.nacos.server-addr:unknown}")
    private String serverAddr;

    @Value("${spring.cloud.nacos.config.namespace:public}")
    private String namespace;

    @Value("${spring.cloud.nacos.config.group:DEFAULT_GROUP}")
    private String group;

    @Override
    public Health health() {
        if (!nacosConfigEnabled) {
            return Health.up()
                    .withDetail("status", "LOCAL_MODE")
                    .withDetail("message", "使用本地配置，未启用Nacos配置中心")
                    .build();
        }

        try {
            return Health.up()
                    .withDetail("status", "CONNECTED")
                    .withDetail("serverAddr", serverAddr)
                    .withDetail("namespace", namespace)
                    .withDetail("group", group)
                    .withDetail("message", "Nacos配置中心连接正常")
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("status", "ERROR")
                    .withDetail("serverAddr", serverAddr)
                    .withDetail("error", e.getMessage())
                    .withDetail("message", "Nacos配置中心连接失败")
                    .build();
        }
    }
}
