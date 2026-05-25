
# 项目模板 - Spring Boot 3.4 + Vue 3 + TypeScript

基于云原生轻量化架构的企业级项目模板，适用于中小规模信息化项目开发，包含政企信息化、政务、园区、校园、OA、台账类项目。

## 技术栈

| 分类 | 技术 | 版本 | 说明 |
| :--- | :--- | :--- | :--- |
| 语言 | Java | 21 | LTS 版本，性能稳定，生态成熟 |
| 语言 | TypeScript | 5.x | 类型安全的 JavaScript |
| 后端框架 | Spring Boot | 3.4.x | 社区成熟，生态完善 |
| 微服务 | Spring Cloud Alibaba | 2023.0.1.0 | 轻量化微服务支持 |
| 前端框架 | Vue | 3.4.x | 渐进式框架，组合式 API |
| 前端构建 | Vite | 6.x | 快速构建工具 |
| ORM | MyBatis Plus | 3.5.6 | AI 生成 CRUD 最强，注解清晰 |
| 权限 | Sa-Token | 1.37.0 | 轻量统一权限框架 |
| UI组件 | Element Plus | 2.6.x | 政务/管理系统首选 |
| 状态管理 | Pinia | 2.1.x | 替代 Vuex，AI 更容易编写 |
| 数据库 | MySQL | 8.0+ | 主流关系型数据库 |
| 缓存 | Redis | 7.x | 高性能缓存 |
| 对象存储 | MinIO | 最新版 | 轻量对象存储 |
| 容器 | Docker | 24.x | 容器化部署 |
| 编排 | Docker Compose | 2.x | 轻量编排（中小项目足够） |

## 项目结构

```
project-template/
├── backend/                    # Spring Boot 3.4 后端
│   ├── src/main/java/com/example/
│   │   ├── controller/         # REST API 控制层
│   │   ├── service/            # 业务逻辑层
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 数据库实体
│   │   ├── dto/                # 数据传输对象
│   │   ├── config/             # 配置类（Sa-Token、MinIO等）
│   │   ├── exception/          # 异常处理
│   │   └── util/               # 工具类（MinioUtil等）
│   ├── src/main/resources/
│   │   ├── application.yml     # 主配置
│   │   ├── application-dev.yml # 开发环境
│   │   ├── application-test.yml# 测试环境
│   │   ├── application-pre.yml # 预发环境
│   │   └── application-prod.yml# 生产环境
│   └── Dockerfile
├── frontend/                   # Vue 3 + TypeScript 前端
│   ├── src/
│   │   ├── api/               # API 调用
│   │   ├── views/             # 页面视图
│   │   ├── layout/            # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # 状态管理
│   │   └── utils/             # 工具函数
│   └── Dockerfile
├── deploy/                     # 部署配置（可选）
├── docs/                       # 开发规范文档
│   ├── code-style.md          # 代码规范
│   ├── api-spec.md            # API 规范
│   └── database-spec.md       # 数据库规范
├── docker-compose.yml         # 本地开发环境编排
└── pom.xml                    # Maven 父项目配置
```

## 核心特性

### 后端特性
- **Sa-Token 权限框架** - 轻量统一权限，比 Security 更易让 AI 编写逻辑
- **MyBatis Plus** - 注解规范极强，AI 可一键生成实体、DTO、VO、分页、条件查询、导出导入
- **MinIO 对象存储** - 轻量对象存储，支持文件上传下载
- **EasyExcel** - 高性能 Excel 读写
- **Hutool** - 丰富的工具类库
- **Jackson** - 统一序列化

### 前端特性
- **Vue 3 + TypeScript** - 强制全 TS，严谨度高
- **Element Plus** - 政务/管理系统首选组件库
- **Pinia** - 状态管理，AI 更容易编写
- **Axios 统一封装** - 全局拦截预制

## AI 开发优势

1. **注解规范极强** - AI 可一键生成：实体、DTO、VO、分页、条件查询、导出导入
2. **Sa-Token 权限逻辑极简** - AI 快速写菜单、角色、数据权限
3. **表单/流程/台账/列表类页面** - AI 生成 Vue 代码效率比 React 高 40%
4. **政企信息化项目 100% 适配** - 信创服务器、国产 JDK、国产数据库无缝迁移

## 快速开始

### 前置条件

- JDK 21+
- Node.js 20+
- Maven 3.9+
- Docker & Docker Compose

### 使用 Docker Compose 启动（推荐）

```bash
# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 手动启动

**启动后端服务**
```bash
cd backend
mvn spring-boot:run
```

**启动前端开发服务器**
```bash
cd frontend
npm install
npm run dev
```

### 环境切换

通过 `SPRING_PROFILES_ACTIVE` 环境变量切换环境：

| 环境 | 配置文件 | 说明 |
|------|----------|------|
| dev | application-dev.yml | 开发环境 |
| test | application-test.yml | 测试环境 |
| pre | application-pre.yml | 预发环境 |
| prod | application-prod.yml | 生产环境 |

```bash
# 启动生产环境
java -jar backend.jar --spring.profiles.active=prod
```

## 开发规范

详细规范请参考：
- [代码规范](docs/code-style.md)
- [API 规范](docs/api-spec.md)
- [数据库规范](docs/database-spec.md)

## 发布部署

### 打包
```bash
# 后端打包
cd backend
mvn clean package

# 前端打包
cd frontend
npm run build
```

### Docker 镜像构建
```bash
# 构建后端镜像
docker build -t project-template-backend ./backend

# 构建前端镜像
docker build -t project-template-frontend ./frontend
```

### 私有化部署
支持一键生成私有化部署包，适配客户内网离线部署。

## 许可证

MIT License
