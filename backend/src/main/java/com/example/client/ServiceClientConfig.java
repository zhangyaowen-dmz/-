package com.example.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "microservice.enabled", havingValue = "true")
public class ServiceClientConfig {

    private static final Logger log = LoggerFactory.getLogger(ServiceClientConfig.class);

    @Value("${microservice.feign.enabled:false}")
    private boolean feignEnabled;

    @Value("${microservice.resttemplate.enabled:true}")
    private boolean restTemplateEnabled;

    @Value("${microservice.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${microservice.read-timeout:10000}")
    private int readTimeout;

    @Value("${microservice.retry.enabled:true}")
    private boolean retryEnabled;

    @Value("${microservice.retry.max-attempts:3}")
    private int maxAttempts;

    public boolean isFeignEnabled() {
        return feignEnabled;
    }

    public boolean isRestTemplateEnabled() {
        return restTemplateEnabled;
    }

    public int getConnectTimeout() {
        return connectTimeout;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public boolean isRetryEnabled() {
        return retryEnabled;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public String getTimeoutConfig() {
        return String.format("ConnectTimeout=%dms, ReadTimeout=%dms", connectTimeout, readTimeout);
    }
}
