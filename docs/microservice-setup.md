# 微服务架构扩展点配置说明

## 概述

本配置为项目预留的微服务架构扩展点，通过`microservice.enabled=true`即可启用微服务相关功能。

## 核心配置

### 1. 服务注册与发现

```yaml
microservice:
  enabled: true
  service-name: example-service
  register-center: nacos
```

- **enabled**: 是否启用微服务功能（默认false，不影响现有架构）
- **service-name**: 当前服务实例名称
- **register-center**: 服务注册中心类型（支持nacos、eureka、consul）

### 2. 服务间通信

```yaml
microservice:
  feign:
    enabled: false
  resttemplate:
    enabled: true
  connect-timeout: 5000
  read-timeout: 10000
```

- **feign.enabled**: 是否启用Feign声明式HTTP客户端
- **resttemplate.enabled**: 是否启用RestTemplate作为备选方案
- **connect-timeout**: 连接超时时间（毫秒）
- **read-timeout**: 读取超时时间（毫秒）

### 3. 重试机制

```yaml
microservice:
  retry:
    enabled: true
    max-attempts: 3
```

- **enabled**: 是否启用自动重试
- **max-attempts**: 最大重试次数

## 熔断器配置

```yaml
resilience4j:
  circuitbreaker:
    instances:
      default:
        failure-rate-threshold: 50
        slow-call-rate-threshold: 80
        slow-call-duration-threshold: 2s
        wait-duration-in-open-state: 60s
        permitted-number-of-calls-in-half-open-state: 10
        sliding-window-type: COUNT_BASED
        sliding-window-size: 100
```

### 参数说明

- **failure-rate-threshold**: 失败率阈值（百分比），超过此值则熔断
- **slow-call-rate-threshold**: 慢调用率阈值（百分比）
- **slow-call-duration-threshold**: 慢调用判定时间
- **wait-duration-in-open-state**: 熔断开启持续时间
- **permitted-number-of-calls-in-half-open-state**: 半开状态下允许的调用次数
- **sliding-window-type**: 滑动窗口类型（COUNT_BASED或TIME_BASED）
- **sliding-window-size**: 滑动窗口大小

## 使用方式

### 1. 启用微服务模式

在启动参数中添加：
```bash
java -jar app.jar --spring.profiles.active=microservice
```

或设置环境变量：
```bash
set MICROSERVICE_ENABLED=true
```

### 2. 服务间调用示例

使用RestTemplate：
```java
@Autowired
private RestTemplate restTemplate;

public String callOtherService() {
    return restTemplate.getForObject("http://other-service/api/endpoint", String.class);
}
```

### 3. 熔断器使用示例

```java
@Autowired
private CircuitBreakerRegistry registry;

public void useCircuitBreaker() {
    CircuitBreaker circuitBreaker = registry.circuitBreaker("myService");
    Supplier<String> supplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callService);
    String result = supplier.get();
}
```

## 注意事项

1. **向后兼容**: `microservice.enabled=false`时，项目保持现有架构不变
2. **渐进式迁移**: 可先启用服务注册发现，再逐步迁移服务间调用
3. **配置中心**: 需要提前部署Nacos或其他配置中心服务
4. **网关配置**: 生产环境建议配合Spring Cloud Gateway使用
