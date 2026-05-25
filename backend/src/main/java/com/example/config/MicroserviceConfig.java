package com.example.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "microservice.enabled", havingValue = "true")
public class MicroserviceConfig {

    private static final Logger log = LoggerFactory.getLogger(MicroserviceConfig.class);

    @Value("${microservice.service-name:example-service}")
    private String serviceName;

    @Value("${microservice.register-center:nacos}")
    private String registerCenter;

    @Value("${microservice.config-center:nacos}")
    private String configCenter;

    @Value("${microservice.gateway-url:}")
    private String gatewayUrl;

    @Bean
    public ServiceRegistry serviceRegistry() {
        log.info("初始化微服务注册配置：serviceName={}, registerCenter={}", serviceName, registerCenter);
        return new ServiceRegistry(serviceName, registerCenter);
    }

    @Bean
    public ServiceDiscovery serviceDiscovery() {
        log.info("初始化微服务发现配置：registerCenter={}", registerCenter);
        return new ServiceDiscovery(registerCenter);
    }

    public static class ServiceRegistry {
        private final String serviceName;
        private final String registerCenter;

        public ServiceRegistry(String serviceName, String registerCenter) {
            this.serviceName = serviceName;
            this.registerCenter = registerCenter;
        }

        public String getServiceName() {
            return serviceName;
        }

        public String getRegisterCenter() {
            return registerCenter;
        }

        public String getInstanceId() {
            return serviceName + "-" + System.currentTimeMillis();
        }
    }

    public static class ServiceDiscovery {
        private final String registerCenter;

        public ServiceDiscovery(String registerCenter) {
            this.registerCenter = registerCenter;
        }

        public String getRegisterCenter() {
            return registerCenter;
        }

        public boolean isAvailable(String serviceName) {
            log.debug("查询服务[{}]可用性，注册中心：{}", serviceName, registerCenter);
            return true;
        }
    }
}
