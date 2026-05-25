# 基准模板项目标准化指南

## 一、概述

本文档定义了团队基准模板项目的标准化规范，旨在确保所有新项目能够基于统一的基础架构快速启动开发。

---

## 二、项目结构

### 2.1 标准目录结构

```
project-template/
├── .github/                      # GitHub配置
│   └── workflows/               # CI/CD流水线
├── backend/                      # Spring Boot后端
│   ├── src/main/java/com/example/
│   │   ├── annotation/          # 自定义注解
│   │   ├── aspect/              # AOP切面
│   │   ├── config/              # 配置类
│   │   ├── controller/          # REST控制器
│   │   ├── dto/                 # 数据传输对象
│   │   ├── entity/              # 数据库实体
│   │   ├── exception/           # 异常处理
│   │   ├── filter/              # 过滤器
│   │   ├── mapper/              # 数据访问层
│   │   ├── service/             # 业务逻辑层
│   │   └── util/                # 工具类
│   ├── src/main/resources/      # 配置文件
│   ├── src/test/                # 测试代码
│   └── pom.xml                 # Maven配置
├── frontend/                    # Vue3前端
│   ├── src/
│   │   ├── api/                 # API调用
│   │   ├── layout/              # 布局组件
│   │   ├── router/              # 路由配置
│   │   ├── stores/              # 状态管理
│   │   ├── utils/               # 工具函数
│   │   └── views/               # 页面视图
│   └── package.json            # 依赖配置
├── docs/                        # 项目文档
├── init-project.sh             # Linux初始化脚本
├── init-project.ps1            # Windows初始化脚本
├── docker-compose.yml          # 容器编排
├── deploy.sh                   # 部署脚本
└── README.md                   # 项目说明
```

### 2.2 目录职责说明

| 目录 | 职责 | 是否必须 |
|------|------|----------|
| `annotation/` | 自定义注解定义 | 否 |
| `aspect/` | AOP切面实现 | 否 |
| `config/` | Spring配置类 | 是 |
| `controller/` | REST API控制器 | 是 |
| `dto/` | 请求/响应对象 | 是 |
| `entity/` | 数据库实体 | 是 |
| `exception/` | 异常处理 | 是 |
| `filter/` | 请求过滤器 | 否 |
| `mapper/` | MyBatis映射 | 是 |
| `service/` | 业务逻辑 | 是 |
| `util/` | 工具类 | 否 |

---

## 三、版本控制策略

### 3.1 分支管理

采用 Git Flow 变种策略：

| 分支 | 用途 | 保护策略 |
|------|------|----------|
| `main` | 生产代码 | 需要PR审核 |
| `develop` | 开发整合 | 需要PR审核 |
| `feature/*` | 功能开发 | 普通分支 |
| `hotfix/*` | 紧急修复 | 普通分支 |
| `release/*` | 版本发布 | 临时分支 |

### 3.2 版本号规范

采用语义化版本控制：

```
v{主版本}.{次版本}.{修订版本}[-{预发布版本}]
```

| 版本类型 | 触发条件 | 示例 |
|----------|----------|------|
| 主版本 | 不兼容API变更 | v2.0.0 |
| 次版本 | 向后兼容功能新增 | v1.1.0 |
| 修订版本 | 向后兼容bug修复 | v1.0.1 |
| 预发布版本 | 测试版本 | v1.0.0-beta.1 |

### 3.3 标签管理

```bash
# 创建版本标签
git tag -a v1.0.0 -m "Release v1.0.0"

# 推送标签
git push origin v1.0.0
```

---

## 四、依赖版本控制

### 4.1 后端依赖管理

所有依赖版本在父 `pom.xml` 中统一管理：

| 依赖 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.4.x | 基础框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | 微服务支持 |
| MyBatis Plus | 3.5.6 | ORM框架 |
| Sa-Token | 1.37.0 | 权限框架 |
| Element Plus | 2.6.x | UI组件 |
| Pinia | 2.1.x | 状态管理 |

### 4.2 前端依赖管理

| 依赖 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| Vite | 6.x | 构建工具 |
| TypeScript | 5.x | 类型支持 |
| Element Plus | 2.6.x | UI组件 |
| Pinia | 2.1.x | 状态管理 |

---

## 五、配置管理

### 5.1 多环境配置

| 环境 | 配置文件 | 数据库 |
|------|----------|--------|
| dev | application-dev.yml | MySQL(local) |
| test | application-test.yml | H2(内存) |
| pre | application-pre.yml | MySQL(预发) |
| prod | application-prod.yml | MySQL(生产) |

### 5.2 环境变量注入

生产环境通过环境变量注入敏感配置：

| 环境变量 | 说明 | 示例 |
|----------|------|------|
| `DB_HOST` | 数据库主机 | prod-db |
| `DB_PORT` | 数据库端口 | 3306 |
| `DB_USERNAME` | 数据库用户名 | admin |
| `DB_PASSWORD` | 数据库密码 | **** |

---

## 六、项目克隆机制

### 6.1 使用初始化脚本

**Linux/Mac**：
```bash
# 从模板创建新项目
./init-project.sh my-new-project

# 进入项目目录
cd my-new-project
```

**Windows**：
```powershell
# 从模板创建新项目
.\init-project.ps1 -ProjectName my-new-project

# 进入项目目录
cd my-new-project
```

### 6.2 使用Git模板

```bash
# 创建新项目仓库
git clone --template=path/to/template.git new-project
```

### 6.3 项目初始化步骤

```bash
# 1. 初始化Git仓库
git init

# 2. 安装后端依赖
cd backend && mvn install -DskipTests

# 3. 安装前端依赖
cd frontend && npm install

# 4. 启动服务
# 后端
cd backend && mvn spring-boot:run
# 前端
cd frontend && npm run dev
```

---

## 七、团队协作流程

### 7.1 代码提交规范

采用 Conventional Commits：

```
<type>(<scope>): <description>

[optional body]

[optional footer]
```

| 类型 | 说明 | 示例 |
|------|------|------|
| `feat` | 新增功能 | `feat(user): add login API` |
| `fix` | 修复bug | `fix(auth): fix token expiration` |
| `docs` | 文档更新 | `docs: update API documentation` |
| `style` | 代码格式 | `style: fix indentation` |
| `refactor` | 代码重构 | `refactor: simplify user service` |
| `test` | 测试相关 | `test: add unit tests` |
| `chore` | 构建更新 | `chore: update dependencies` |

### 7.2 PR审核流程

1. 创建功能分支
2. 提交代码并推送
3. 创建Pull Request
4. CI/CD自动检查
5. 代码审核（至少1人批准）
6. 合并到develop分支

### 7.3 代码审查检查清单

- [ ] 代码符合项目规范
- [ ] 代码注释完整
- [ ] 单元测试覆盖核心逻辑
- [ ] CI/CD流水线通过
- [ ] SonarQube质量门禁通过

---

## 八、扩展开发指南

### 8.1 添加新功能模块

```bash
# 1. 创建实体类
backend/src/main/java/com/example/entity/YourEntity.java

# 2. 创建Mapper
backend/src/main/java/com/example/mapper/YourMapper.java

# 3. 创建Service
backend/src/main/java/com/example/service/YourService.java
backend/src/main/java/com/example/service/impl/YourServiceImpl.java

# 4. 创建Controller
backend/src/main/java/com/example/controller/YourController.java

# 5. 创建DTO
backend/src/main/java/com/example/dto/request/YourRequest.java
backend/src/main/java/com/example/dto/response/YourResponse.java
```

### 8.2 添加前端页面

```bash
# 1. 创建页面组件
frontend/src/views/YourPage.vue

# 2. 添加路由
frontend/src/router/index.ts

# 3. 添加API调用
frontend/src/api/yourApi.ts

# 4. 更新侧边栏菜单
frontend/src/layout/Layout.vue
```

---

## 九、最佳实践

### 9.1 代码规范

- **Java**: 遵循阿里巴巴Java开发规范
- **TypeScript**: 使用ESLint + Prettier
- **命名规范**: 
  - 类名: PascalCase
  - 方法名: camelCase
  - 变量名: camelCase
  - 文件: kebab-case

### 9.2 安全规范

- 密码使用BCrypt加密
- 使用Sa-Token进行权限控制
- 接口限流防止攻击
- CORS白名单限制

### 9.3 性能规范

- 使用Redis缓存热点数据
- 数据库查询添加索引
- 使用MyBatis Plus分页
- 避免N+1查询问题

---

## 十、维护与支持

### 10.1 模板更新策略

- 定期更新依赖版本
- 修复模板中的bug
- 添加新的通用功能
- 更新文档和示例

### 10.2 版本兼容性

| 模板版本 | Spring Boot | Vue | 支持状态 |
|----------|-------------|-----|----------|
| v1.x | 3.4.x | 3.4.x | 支持 |

### 10.3 问题反馈

通过GitHub Issues提交问题：
- 描述问题重现步骤
- 提供环境信息
- 附上错误日志

---

**版本**: v1.0  
**最后更新**: 2024年1月  
**维护团队**: 架构组