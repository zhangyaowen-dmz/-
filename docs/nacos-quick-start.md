# Nacos统一配置中心快速部署指南

## 一键部署Nacos

### Linux/Mac

```bash
cd 项目根目录
chmod +x nacos-quick-start.sh
./nacos-quick-start.sh
```

### Windows

```powershell
# 使用Docker Desktop部署
docker run -d `
  --name nacos-standalone `
  -p 8848:8848 `
  -p 9848:9848 `
  -e MODE=standalone `
  nacos/nacos-server:v2.2.3
```

## 访问Nacos

- 控制台地址：http://localhost:8848/nacos
- 默认账号：nacos
- 默认密码：nacos

## 快速开始

### 1. 创建命名空间

在Nacos控制台创建以下命名空间：

| Namespace ID | 名称 | 描述 |
|--------------|------|------|
| dev | 开发环境 | Development |
| test | 测试环境 | Test |
| pre | 预发环境 | Pre-Production |
| prod | 生产环境 | Production |

### 2. 导入配置模板

配置模板位于 `docs/nacos-templates/` 目录：

```
nacos-templates/
├── common-config.yaml         # 公共配置（日志、监控等）
├── datasource-config.yaml     # 数据源配置
├── redis-config.yaml          # Redis配置
├── minio-config.yaml          # MinIO配置
└── example-service.yaml      # 应用完整配置
```

导入步骤：

1. 登录Nacos控制台
2. 进入「配置管理」→「配置列表」
3. 选择对应的Namespace（dev/test/pre/prod）
4. 选择Group（DEFAULT_GROUP）
5. 点击「导入配置」按钮
6. 选择对应的yaml文件
7. 点击「提交」

### 3. 配置示例

#### 创建公共配置（COMMON_GROUP）

在Public命名空间创建 `common-config.yaml`：

```yaml
logging:
  level:
    root: INFO
    com.example: DEBUG

resilience4j:
  ratelimiter:
    instances:
      default:
        limit-for-period: 100
        limit-refresh-period: 1s
```

#### 创建应用配置（DEFAULT_GROUP）

在dev命名空间创建 `example-service.yaml`：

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

cors:
  allowed-origins: http://localhost:5173
```

### 4. 启动应用

```bash
# 启用配置中心
java -jar backend.jar `
  --spring.cloud.nacos.server-addr=localhost:8848 `
  --spring.cloud.nacos.config.enabled=true `
  --spring.cloud.nacos.config.namespace=dev `
  --spring.cloud.nacos.username=nacos `
  --spring.cloud.nacos.password=nacos
```

## 验证配置中心

### 健康检查

```bash
curl http://localhost:8080/api/config/health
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

### 查看配置状态

```bash
curl http://localhost:8080/api/config/status
```

### 刷新配置

```bash
curl -X POST http://localhost:8080/api/config/refresh
```

## 配置热更新

### 修改配置

1. 登录Nacos控制台
2. 找到对应的配置
3. 点击「编辑」
4. 修改配置内容
5. 点击「发布」

### 触发刷新

```bash
curl -X POST http://localhost:8080/api/config/refresh
```

### 查看应用日志

```bash
docker logs -f template-backend
```

确认日志中显示：

```
[NacosConfig] Received config change: dataId=example-service.yaml, group=DEFAULT_GROUP
[NacosConfig] Config refreshed successfully
```

## 常见问题

### Q1: 配置不生效？

1. 检查配置Data ID是否与bootstrap.yml中一致
2. 确认Namespace和Group配置正确
3. 调用刷新接口确认应用接收到配置变更
4. 查看应用日志确认配置加载情况

### Q2: 连接失败？

```bash
# 检查Nacos服务状态
docker ps | grep nacos

# 检查端口占用
netstat -an | grep 8848

# 查看Nacos日志
docker logs -f nacos-standalone
```

### Q3: 如何回滚配置？

1. 进入配置列表
2. 点击配置右侧「详情」
3. 选择「历史版本」
4. 选择要回滚的版本
5. 点击「回滚」

## 生产环境建议

### 1. Nacos集群部署

```yaml
# docker-compose-cluster.yml
version: '3.8'

services:
  nacos1:
    image: nacos/nacos-server:v2.2.3
    container_name: nacos1
    ports:
      - "8848:8848"
      - "9848:9848"
    environment:
      MODE: cluster
      NACOS_SERVERS: nacos1:8848 nacos2:8848 nacos3:8848
      JVM_XMS: 512m
      JVM_XMX: 1024m
    volumes:
      - ./nacos1/logs:/home/nacos/logs
    networks:
      - nacos-network

networks:
  nacos-network:
    driver: bridge
```

### 2. 配置加密

Nacos支持配置加密插件，可以使用AES、SM4等算法加密敏感配置。

### 3. 权限控制

- 启用Nacos认证
- 配置用户权限
- 开启操作审计

### 4. 监控告警

配置告警规则，当配置异常时发送通知：

```yaml
alert:
  enabled: true
  email:
    - admin@example.com
  webhook:
    - url: https://your-webhook.com/alert
```

## 文档参考

- [统一配置中心详细文档](config-center-setup.md)
- [Nacos官方文档](https://nacos.io/zh-cn/docs/what-is-nacos.html)
- [Spring Cloud Alibaba配置中心](https://spring-cloud-alibaba-group.github.io/github-pages/2023.0.1.2/zh-cn/user-guide/nacos/2023-0-1-2-user-guide-nacos-config.html)
