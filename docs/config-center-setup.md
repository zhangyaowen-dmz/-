# 统一配置中心

## 一、架构概述

本系统采用**Nacos作为统一配置中心**，实现配置的集中管理、动态更新和环境隔离。

### 核心特性

- **本地配置优先**：未启用配置中心时，使用本地配置文件
- **配置热更新**：支持运行时动态刷新配置，无需重启
- **多环境隔离**：通过Namespace和Group实现环境隔离
- **配置版本管理**：Nacos提供配置版本历史和回滚功能
- **配置监听机制**：支持配置变更实时推送和告警

### 架构设计

```
┌─────────────────────────────────────────────────────┐
│                    Nacos Server                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  │
│  │   Public     │  │    Dev      │  │   Prod      │  │
│  │  Namespace   │  │  Namespace  │  │  Namespace  │  │
│  │              │  │             │  │             │  │
│  │  COMMON_GROUP│  │ DEFAULT_GROUP│  │ DEFAULT_GROUP│  │
│  └─────────────┘  └─────────────┘  └─────────────┘  │
└─────────────────────────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────┐
│                  Application                         │
│  ┌──────────────────────────────────────────────┐   │
│  │              Bootstrap Configuration          │   │
│  │  - spring.cloud.nacos.config.enabled         │   │
│  │  - spring.cloud.nacos.server-addr             │   │
│  │  - spring.cloud.nacos.config.namespace       │   │
│  │  - spring.cloud.nacos.config.group            │   │
│  └──────────────────────────────────────────────┘   │
│                           │                          │
│                           ▼                          │
│  ┌──────────────────────────────────────────────┐   │
│  │           Shared Configs (共享配置)            │   │
│  │  - common-config.yaml                        │   │
│  └──────────────────────────────────────────────┘   │
│                           │                          │
│                           ▼                          │
│  ┌──────────────────────────────────────────────┐   │
│  │         Extension Configs (扩展配置)           │   │
│  │  - datasource-config.yaml                    │   │
│  │  - redis-config.yaml                         │   │
│  │  - minio-config.yaml                         │   │
│  └──────────────────────────────────────────────┘   │
│                           │                          │
│                           ▼                          │
│  ┌──────────────────────────────────────────────┐   │
│  │         Application Config (应用配置)          │   │
│  │  - example-service.yaml                      │   │
│  └──────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘
```

## 二、快速开始

### 1. 启动Nacos Server

使用Docker快速启动Nacos：

```bash
docker run --name nacos-standalone \
  -e MODE=standalone \
  -p 8848:8848 \
  -p 9848:9848 \
  -d nacos/nacos-server:v2.2.3
```

访问控制台：http://localhost:8848/nacos
默认账号密码：nacos/nacos

### 2. 创建配置

在Nacos控制台创建以下配置：

#### 2.1 创建Namespace

在Nacos控制台「命名空间」页面创建：
- `dev` - 开发环境
- `test` - 测试环境
- `pre` - 预发环境
- `prod` - 生产环境

#### 2.2 创建公共配置（COMMON_GROUP）

创建 `common-config.yaml`：

```yaml
logging:
  level:
    root: INFO
    com.example: DEBUG
```

#### 2.3 创建应用配置（DEFAULT_GROUP）

创建 `example-service.yaml`（根据环境选择对应Namespace）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/example_db
    username: admin
    password: admin123

  data:
    redis:
      host: localhost
      port: 6379

server:
  port: 8080
```

### 3. 启用配置中心

#### 方式一：环境变量

```bash
set NACOS_SERVER_ADDR=localhost:8848
set NACOS_CONFIG_ENABLED=true
set NACOS_USERNAME=nacos
set NACOS_PASSWORD=nacos
set NACOS_CONFIG_NAMESPACE=dev
set NACOS_CONFIG_GROUP=DEFAULT_GROUP

java -jar example-service.jar
```

#### 方式二：启动参数

```bash
java -jar example-service.jar \
  --spring.cloud.nacos.server-addr=localhost:8848 \
  --spring.cloud.nacos.config.enabled=true \
  --spring.cloud.nacos.username=nacos \
  --spring.cloud.nacos.password=nacos \
  --spring.cloud.nacos.config.namespace=dev
```

#### 方式三：配置文件

创建 `bootstrap-prod.yml`：

```yaml
spring:
  cloud:
    nacos:
      server-addr: ${NACOS_SERVER_ADDR}
      username: ${NACOS_USERNAME}
      password: ${NACOS_PASSWORD}
      config:
        enabled: true
        namespace: ${NACOS_CONFIG_NAMESPACE}
        group: ${NACOS_CONFIG_GROUP}
```

启动命令：

```bash
java -jar example-service.jar --spring.profiles.active=prod
```

## 三、配置结构

### 本地配置（优先级低）

```
backend/src/main/resources/
├── application.yml          # 公共配置
├── application-dev.yml     # 开发环境
├── application-test.yml     # 测试环境
├── application-pre.yml     # 预发环境
├── application-prod.yml     # 生产环境
├── bootstrap.yml            # Nacos引导配置（默认禁用）
└── bootstrap-dev.yml        # 开发环境Nacos配置
```

### Nacos配置（优先级高）

```
Nacos Server
├── Public Namespace
│   └── COMMON_GROUP
│       └── common-config.yaml        # 所有环境共享
│
├── Dev Namespace
│   └── DEFAULT_GROUP
│       ├── datasource-config.yaml     # 数据源配置
│       ├── redis-config.yaml         # Redis配置
│       ├── minio-config.yaml         # MinIO配置
│       └── example-service.yaml      # 应用配置
│
├── Test Namespace
│   └── DEFAULT_GROUP
│       └── ...
│
├── Pre Namespace
│   └── DEFAULT_GROUP
│       └── ...
│
└── Prod Namespace
    └── DEFAULT_GROUP
        └── ...
```

### 配置加载顺序

1. **bootstrap.yml** - 引导配置，Nacos连接参数
2. **Shared Configs** - 共享配置（common-config.yaml）
3. **Extension Configs** - 扩展配置（datasource、redis、minio）
4. **Application Config** - 应用自身配置（覆盖前面的配置）
5. **本地配置文件** - 本地application-*.yml

## 四、配置示例

### 完整配置示例

创建 `example-service.yaml`：

```yaml
spring:
  application:
    name: example-service
  
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:example_db}?useSSL=false&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      minimum-idle: 5
      maximum-pool-size: 20
      idle-timeout: 300000
  
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      database: 0
      timeout: 10000ms
  
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 100MB

server:
  port: ${SERVER_PORT:8080}

minio:
  endpoint: ${MINIO_ENDPOINT:http://localhost:9000}
  access-key: ${MINIO_ACCESS_KEY}
  secret-key: ${MINIO_SECRET_KEY}
  bucket-name: ${MINIO_BUCKET_NAME:example}

sa-token:
  token-name: Authorization
  timeout: 86400000
  activity-timeout: -1
  is-concurrent: true
  is-share: false
  token-style: uuid
  is-log: true

cors:
  allowed-origins: ${CORS_ALLOWED_ORIGINS}
  production-whitelist-only: true

logging:
  level:
    com.example: ${LOG_LEVEL:DEBUG}
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"

resilience4j:
  ratelimiter:
    instances:
      default:
        limit-for-period: 100
        limit-refresh-period: 1s
      login:
        limit-for-period: 10
        limit-refresh-period: 1m
      sensitive:
        limit-for-period: 5
        limit-refresh-period: 10s
```

## 五、配置管理接口

### 健康检查

```bash
GET /api/config/health
```

响应示例：

```json
{
  "status": "UP",
  "details": {
    "serverAddr": "localhost:8848",
    "namespace": "dev",
    "group": "DEFAULT_GROUP",
    "message": "Nacos配置中心连接正常"
  }
}
```

### 配置状态

```bash
GET /api/config/status
```

响应示例：

```json
{
  "enabled": true,
  "serverAddr": "localhost:8848",
  "namespace": "dev",
  "group": "DEFAULT_GROUP",
  "profile": "dev",
  "healthStatus": {
    "status": "CONNECTED"
  }
}
```

### 刷新配置

```bash
POST /api/config/refresh
```

响应示例：

```json
{
  "success": true,
  "message": "配置刷新请求已提交",
  "timestamp": 1706083200000
}
```

### 监听配置列表

```bash
GET /api/config/watched
```

响应示例：

```json
{
  "watchedConfigs": ["datasource-config.yaml", "redis-config.yaml"]
}
```

## 六、配置热更新

### 启用热更新

配置项：

```yaml
spring:
  cloud:
    nacos:
      config:
        refresh-enabled: true
```

### 使用方式

在Bean上添加 `@RefreshScope` 注解：

```java
@RestController
@RequestMapping("/api/user")
@RefreshScope
public class UserController {
    
    @Value("${custom.timeout:30}")
    private int timeout;
    
    @GetMapping("/info")
    public String getInfo() {
        return "Timeout: " + timeout;
    }
}
```

修改Nacos配置后，调用刷新接口：

```bash
POST /api/config/refresh
```

### 监听配置变化

使用 `@NacosConfigurationProperties` 或实现 `NacosConfigListener`：

```java
@NacosConfigurationProperties(dataId = "my-config.yaml", autoRefreshed = true)
@Component
public class MyConfig {
    private String value;
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
}
```

## 七、最佳实践

### 1. 配置分层

- **公共配置**：日志级别、监控配置、限流规则
- **基础设施配置**：数据库、Redis、MinIO
- **应用配置**：业务参数、功能开关

### 2. 环境隔离

```
Namespace: dev | test | pre | prod
  └── Group: DEFAULT_GROUP | COMMON_GROUP
```

### 3. 敏感信息

敏感配置（密码、密钥）使用环境变量注入：

```yaml
database:
  password: ${DB_PASSWORD}
```

### 4. 配置版本管理

Nacos支持配置版本历史和回滚：
- 修改配置前先发布新版本
- 测试验证后切换版本
- 出问题可快速回滚

### 5. 配置审计

开启Nacos操作审计日志，记录：
- 配置变更时间
- 变更操作人
- 变更前后内容

## 八、常见问题

### Q1: 配置中心连接失败？

检查项：
1. Nacos服务是否启动：`docker ps | grep nacos`
2. 网络是否通畅：`telnet localhost 8848`
3. 账号密码是否正确
4. 命名空间ID是否正确

### Q2: 配置不生效？

1. 确认配置Data ID和Group正确
2. 检查配置格式（YAML语法）
3. 调用 `/api/config/refresh` 手动刷新
4. 查看应用日志确认配置加载情况

### Q3: 如何回滚配置？

1. 登录Nacos控制台
2. 进入「配置管理」→「配置列表」
3. 选择对应的配置
4. 点击「历史版本」查看历史
5. 选择版本进行回滚

### Q4: 如何切换环境？

```bash
# 开发环境
set NACOS_CONFIG_NAMESPACE=dev
java -jar app.jar --spring.profiles.active=dev

# 生产环境
set NACOS_CONFIG_NAMESPACE=prod
java -jar app.jar --spring.profiles.active=prod
```

## 九、监控与告警

### 配置变更告警

在Nacos控制台配置告警规则：

```yaml
alert:
  enabled: true
  email: admin@example.com
  webhook: http://your-webhook.com/alert
```

### 配置健康监控

通过Actuator端点监控：

```bash
GET /actuator/health/nacosConfigHealth
```

## 十、总结

通过本配置中心方案，您可以实现：

✅ 配置集中管理
✅ 多环境无缝切换
✅ 配置热更新
✅ 版本管理和回滚
✅ 配置审计和监控

**下一步**：部署Nacos Server，导入配置模板，开始使用统一配置中心！
