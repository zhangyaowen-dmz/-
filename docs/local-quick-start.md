# AI项目模板 - 本地快速启动指南

## 目录结构合理性检查报告

### ✅ 检查结果：项目目录结构合理且完整

当前项目采用**前后端分离架构**，目录组织清晰、层次分明，符合现代企业级项目规范。

### 目录结构说明

```
AI项目模板/
├── .github/workflows/          # GitHub Actions CI/CD配置
├── .trae/specs/                # 架构规格说明文档
├── backend/                    # Spring Boot后端项目
│   ├── src/main/java/com/example/
│   │   ├── annotation/         # 自定义注解
│   │   ├── aspect/             # AOP切面
│   │   ├── client/             # 客户端配置
│   │   ├── config/             # 配置类
│   │   ├── controller/         # 控制器层
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # 数据库实体
│   │   ├── exception/          # 异常处理
│   │   ├── filter/             # 过滤器
│   │   ├── generator/          # 代码生成器
│   │   ├── mapper/             # MyBatis Mapper
│   │   ├── service/            # 业务逻辑层
│   │   ├── util/               # 工具类
│   │   └── Application.java    # 启动类
│   ├── src/main/resources/     # 资源文件
│   ├── src/test/               # 测试代码
│   └── pom.xml                 # Maven配置
├── frontend/                   # Vue 3前端项目
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── layout/             # 布局组件
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # 状态管理
│   │   ├── utils/              # 工具函数
│   │   ├── views/              # 页面视图
│   │   └── main.ts             # 入口文件
│   └── package.json            # NPM配置
├── docs/                       # 项目文档
│   ├── nacos-templates/        # Nacos配置模板
│   └── *.md                    # 各类规范文档
├── docker-compose*.yml         # Docker Compose配置
├── quick-start.sh              # 一键启动脚本
└── README.md                   # 项目说明
```

### ✅ 目录优点

1. **架构清晰**：前后端完全分离，职责分明
2. **分层合理**：后端采用标准的Controller-Service-Mapper三层架构
3. **规范齐全**：有完整的代码规范、API规范、数据库规范
4. **支持完善**：包含Docker部署、CI/CD、测试框架
5. **文档完备**：有详细的部署文档、配置文档、使用文档

---

## 快速启动（Docker方式，推荐）

### 方式一：使用一键启动脚本（最简单）

#### Linux/Mac

```bash
# 1. 进入项目目录
cd 项目目录

# 2. 给脚本添加执行权限
chmod +x quick-start.sh

# 3. 启动（推荐使用dev模式）
./quick-start.sh dev

# 查看帮助
./quick-start.sh help
```

#### Windows (PowerShell)

```powershell
# 1. 进入项目目录
cd 项目目录

# 2. 使用Docker Compose直接启动
docker-compose -f docker-compose.dev.yml up -d --build
```

### 方式二：直接使用Docker Compose

#### 完整模式（含Nacos配置中心）

```bash
docker-compose -f docker-compose.full.yml up -d --build
```

#### 开发模式（推荐）

```bash
docker-compose -f docker-compose.dev.yml up -d --build
```

#### 最小模式（快速体验）

```bash
docker-compose -f docker-compose.min.yml up -d --build
```

### 查看服务状态

```bash
# 查看容器状态
docker ps

# 查看服务日志
docker-compose -f docker-compose.dev.yml logs -f
```

### 停止服务

```bash
# 停止但保留数据
./quick-start.sh stop

# 或使用Docker Compose
docker-compose -f docker-compose.dev.yml stop

# 停止并删除数据（谨慎使用）
./quick-start.sh down
```

---

## 访问服务

启动成功后，您可以访问以下服务：

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端页面 | http://localhost:5173 | Vue 3管理后台 |
| 后端API | http://localhost:8080 | Spring Boot API |
| Swagger文档 | http://localhost:8080/swagger-ui.html | API接口文档 |
| MinIO控制台 | http://localhost:9001 | 对象存储管理 |
| Nacos控制台 | http://localhost:8848/nacos | 配置中心（仅full模式） |

### 默认账号

| 服务 | 用户名 | 密码 |
|------|--------|------|
| MinIO | admin | admin123 |
| Nacos | nacos | nacos |
| MySQL | admin | admin |

---

## 本地手动启动（不使用Docker）

如果您想在本地直接运行，而不使用Docker，请参考以下步骤。

### 前置条件

确保您已安装：
- JDK 21+
- Node.js 20+
- Maven 3.9+
- MySQL 8.0+
- Redis 7+
- MinIO（可选）

### 启动后端

```bash
# 1. 进入后端目录
cd backend

# 2. 编译项目
mvn clean compile

# 3. 启动项目
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 启动前端

```bash
# 1. 进入前端目录
cd frontend

# 2. 安装依赖
npm install

# 3. 启动开发服务器
npm run dev
```

### 配置本地数据库

如果您不使用Docker中的MySQL，需要修改配置文件：

1. 修改 `backend/src/main/resources/application-dev.yml`
2. 配置正确的数据库连接信息
3. 执行 `schema.sql` 初始化数据库

---

## 常见问题

### Q1: Docker启动失败怎么办？

1. 检查Docker是否正常运行
2. 检查端口是否被占用（3306、6379、8080、5173、9000、9001、8848）
3. 查看详细日志：`docker-compose -f docker-compose.dev.yml logs`

### Q2: 前端无法连接后端？

1. 确保后端服务已完全启动（健康检查通过）
2. 检查 `VITE_API_URL` 环境变量配置
3. 查看浏览器控制台的网络请求

### Q3: 如何切换环境？

```bash
# 开发环境
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 测试环境
mvn spring-boot:run -Dspring-boot.run.profiles=test

# 生产环境
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Q4: 如何启用Nacos配置中心？

1. 使用full模式启动：`./quick-start.sh full`
2. 或修改后端环境变量：`NACOS_CONFIG_ENABLED=true`
3. 详细参考：[docs/nacos-quick-start.md](nacos-quick-start.md)

---

## 下一步

- 了解项目架构：[README.md](../README.md)
- 配置Nacos：[docs/nacos-quick-start.md](nacos-quick-start.md)
- 代码规范：[docs/code-style.md](code-style.md)
- API规范：[docs/api-spec.md](api-spec.md)
- 数据库规范：[docs/database-spec.md](database-spec.md)

---

## 项目优势总结

1. ✅ **开箱即用**：一键启动，无需复杂配置
2. ✅ **架构完整**：包含后端、前端、数据库、缓存、对象存储
3. ✅ **规范齐全**：代码规范、API规范、数据库规范一应俱全
4. ✅ **灵活部署**：支持多种部署模式（full/dev/min）
5. ✅ **文档完善**：从快速启动到深度使用，文档齐全
6. ✅ **向后兼容**：可选择启用或不启用高级特性（如Nacos）

**祝您使用愉快！** 🎉
