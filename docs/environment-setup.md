# 开发环境配置指南

## 一、环境要求

### 必需组件

| 组件 | 版本 | 用途 |
|------|------|------|
| Java | 21 | 后端运行环境 |
| Maven | 3.9.x | 后端构建工具 |
| Node.js | 20.x | 前端运行环境 |
| npm | 10.x+ | 前端包管理 |
| MySQL | 8.x | 数据库（可选，开发可用H2） |
| Redis | 7.x | 缓存（可选） |

### 可选组件

| 组件 | 版本 | 用途 |
|------|------|------|
| MinIO | 2024.x | 对象存储 |
| Docker | 24.x | 容器化部署 |

---

## 二、安装步骤

### 2.1 Java 21 安装

**下载地址**：
- https://download.oracle.com/java/21/latest/jdk-21_windows-x64_bin.exe

**安装步骤**：
1. 运行安装程序，选择默认安装路径
2. 设置环境变量：
   - `JAVA_HOME=C:\Program Files\Java\jdk-21`
   - 将 `%JAVA_HOME%\bin` 添加到 PATH

**验证**：
```bash
java -version
# 输出类似：java version "21" 2023-09-19 LTS
```

### 2.2 Maven 安装

**下载地址**：
- https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip

**安装步骤**：
1. 解压到 `C:\DevTools\apache-maven-3.9.9`
2. 设置环境变量：
   - `MAVEN_HOME=C:\DevTools\apache-maven-3.9.9`
   - 将 `%MAVEN_HOME%\bin` 添加到 PATH

**验证**：
```bash
mvn -v
# 输出类似：Apache Maven 3.9.9
```

### 2.3 Node.js 安装

**下载地址**：
- https://nodejs.org/dist/v20.11.0/node-v20.11.0-x64.msi

**安装步骤**：
1. 运行安装程序，选择默认安装路径
2. 安装完成后自动添加到 PATH

**验证**：
```bash
node -v
npm -v
```

---

## 三、项目启动

### 3.1 后端启动

```bash
cd backend
mvn spring-boot:run
```

**访问地址**：
- API文档：http://localhost:8080/swagger-ui.html
- 健康检查：http://localhost:8080/api/health

### 3.2 前端启动

```bash
cd frontend
npm install
npm run dev
```

**访问地址**：http://localhost:5173

### 3.3 使用 Docker Compose（推荐）

```bash
docker-compose up -d
```

---

## 四、环境变量配置

### 4.1 后端环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| DB_HOST | 数据库主机 | localhost |
| DB_PORT | 数据库端口 | 3306 |
| DB_NAME | 数据库名称 | example_db |
| DB_USERNAME | 数据库用户名 | admin |
| DB_PASSWORD | 数据库密码 | password |
| REDIS_HOST | Redis主机 | localhost |
| REDIS_PORT | Redis端口 | 6379 |

### 4.2 多环境配置

```bash
# 开发环境
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 测试环境
mvn spring-boot:run -Dspring-boot.run.profiles=test

# 生产环境
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

---

## 五、本地测试验证

### 5.1 健康检查

```bash
curl http://localhost:8080/api/health
# 预期响应：{"status":"UP","environment":"dev","timestamp":...}
```

### 5.2 用户登录测试

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

### 5.3 前端构建测试

```bash
cd frontend
npm run build
# 预期：构建成功，生成 dist 目录
```

---

## 六、常见问题

### Q1: Java/Maven 命令找不到

**解决方案**：
1. 检查环境变量是否正确设置
2. 重启终端或重新登录
3. 验证 PATH 中是否包含对应路径

### Q2: 数据库连接失败

**解决方案**：
1. 确保 MySQL/Redis 服务已启动
2. 检查配置文件中的连接信息
3. 使用测试环境（H2内存数据库）进行开发

### Q3: 前端依赖安装失败

**解决方案**：
```bash
npm install --legacy-peer-deps
# 或
npm install --force
```

---

## 七、工具下载链接汇总

| 工具 | 下载链接 |
|------|----------|
| Java 21 | https://download.oracle.com/java/21/latest/jdk-21_windows-x64_bin.exe |
| Maven | https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip |
| Node.js | https://nodejs.org/dist/v20.11.0/node-v20.11.0-x64.msi |
| MySQL | https://dev.mysql.com/downloads/installer/ |
| Redis | https://github.com/tporadowski/redis/releases |

---

**版本**: v1.0  
**最后更新**: 2024年1月