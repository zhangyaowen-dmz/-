
package com.example.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebConfig.class);

    @Value("${spring.profiles.active:unknown}")
    private String activeProfile;

    @Value("${cors.allowed-origins:}")
    private String allowedOrigins;

    @Value("${cors.production-whitelist-only:true}")
    private boolean productionWhitelistOnly;

    @PostConstruct
    public void validateCorsConfig() {
        if (!StringUtils.hasText(allowedOrigins)) {
            log.error("CORS配置错误：allowed-origins不能为空，请检查配置文件");
            throw new IllegalStateException("CORS allowed-origins must be configured");
        }

        if (allowedOrigins.contains("*")) {
            if ("prod".equals(activeProfile)) {
                log.error("CORS安全警告：生产环境禁止使用通配符*配置，允许的域名为：{}", allowedOrigins);
                throw new IllegalStateException("Production environment must use specific domain whitelist for CORS");
            } else {
                log.warn("CORS配置警告：开发/测试环境使用了通配符*，生产环境必须配置具体域名白名单");
            }
        }

        if ("prod".equals(activeProfile) && productionWhitelistOnly) {
            List<String> origins = Arrays.asList(allowedOrigins.split(","));
            if (origins.size() > 5) {
                log.warn("CORS配置警告：生产环境配置的域名数量过多({})，请确认是否需要精简", origins.size());
            }
            log.info("CORS生产环境域名白名单已配置，共{}个域名：{}", origins.size(), origins);
        }
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (!StringUtils.hasText(allowedOrigins)) {
            log.error("CORS配置错误：allowed-origins为空，拒绝启用跨域配置");
            return;
        }

        List<String> origins = Arrays.asList(allowedOrigins.split(","));
        registry.addMapping("/api/**")
                .allowedOrigins(origins.toArray(new String[0]))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

}
