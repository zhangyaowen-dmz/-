# API 文档管理机制

## 一、概述

本规范旨在建立系统化的API文档管理机制，确保后端API实现完成后能自动或半自动生成配套文档，并保证文档与代码的一致性。

## 二、API文档标准

### 2.1 文档结构规范

```
API文档
├── 接口基本信息
│   ├── 接口路径
│   ├── HTTP方法
│   ├── 所属模块
│   ├── 接口描述
│   └── 版本号
├── 请求参数
│   ├── 请求头
│   ├── 路径参数
│   ├── 查询参数
│   └── 请求体
├── 响应数据
│   ├── 成功响应
│   ├── 失败响应
│   └── 状态码说明
├── 示例
│   ├── 请求示例
│   └── 响应示例
└── 备注说明
```

### 2.2 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 接口路径 | 小写+连字符 | `/api/users/list` |
| 请求体 | 驼峰命名 | `userCreateRequest` |
| 响应体 | 驼峰命名 | `userResponse` |
| 枚举值 | 大写+下划线 | `STATUS_ACTIVE` |

### 2.3 状态码规范

| 状态码 | 含义 | 使用场景 |
|--------|------|----------|
| 200 | 请求成功 | 通用成功响应 |
| 201 | 创建成功 | POST创建资源 |
| 400 | 参数错误 | 请求参数校验失败 |
| 401 | 未认证 | 用户未登录或token失效 |
| 403 | 无权限 | 用户无操作权限 |
| 404 | 资源不存在 | 请求的资源不存在 |
| 429 | 请求频繁 | 接口限流触发 |
| 500 | 服务器错误 | 系统内部异常 |

### 2.4 响应格式规范

#### 成功响应
```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1704067200000
}
```

#### 分页响应
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  },
  "timestamp": 1704067200000
}
```

#### 错误响应
```json
{
  "code": 400,
  "message": "参数错误：用户名不能为空",
  "data": null,
  "timestamp": 1704067200000
}
```

## 三、代码与文档关联机制

### 3.1 注解规范

#### Controller层注解

```java
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {
    
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "根据用户名和密码进行登录")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "登录成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    })
    public ApiResponse<LoginResponse> login(
        @Valid @RequestBody 
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "登录请求")
        LoginRequest request
    ) {
        // ...
    }
}
```

#### DTO注解

```java
@Data
@Schema(description = "用户登录请求")
public class LoginRequest {
    
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", example = "password", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
```

### 3.2 文档生成流程

```
代码编写 → 添加注解 → 启动应用 → 自动生成OpenAPI文档 → Swagger UI展示
     ↓                          ↓
  添加@Tag/@Operation       SpringDoc自动扫描
  @Schema注解               生成openapi.json
```

## 四、版本控制与变更追踪

### 4.1 API版本管理

#### 版本标识方式

| 方式 | 说明 | 示例 |
|------|------|------|
| 路径版本 | URL中包含版本号 | `/api/v1/users` |
| 请求头版本 | 通过Header传递 | `X-API-Version: 1.0` |

#### 版本演进策略

```
v1.0.0 - 初始版本
  ├── /api/v1/users - 用户管理
  └── /api/v1/auth - 认证接口

v1.1.0 - 新增功能
  ├── /api/v1/orders - 订单管理（新增）
  └── /api/v1/users/{id}/profile - 用户详情（新增）

v2.0.0 - 重构版本
  ├── /api/v2/users - 用户管理（重构）
  └── /api/v2/auth - 认证接口（重构）
```

### 4.2 变更日志

#### 变更类型

| 类型 | 标识 | 说明 |
|------|------|------|
| 新增 | ✨ | 新增API接口 |
| 修改 | 🔧 | 修改现有API |
| 删除 | 🗑️ | 删除API接口 |
| 废弃 | ⚠️ | 标记为废弃，后续版本删除 |

#### 变更日志格式

```markdown
## v1.0.1 (2024-01-15)

### ✨ 新增
- 添加用户注册接口 `/api/v1/users/register`
- 添加订单列表接口 `/api/v1/orders`

### 🔧 修改
- 修改用户登录接口，新增验证码参数
- 更新用户详情接口响应字段

### ⚠️ 废弃
- 标记 `/api/v1/users/old-login` 为废弃，建议使用 `/api/v1/users/login`
```

### 4.3 文档版本控制

- 使用Git管理文档变更
- 每个版本发布时生成文档快照
- 支持历史版本文档查阅

## 五、文档访问与使用

### 5.1 文档访问地址

| 环境 | 地址 |
|------|------|
| 开发环境 | http://localhost:8080/swagger-ui.html |
| 测试环境 | http://test-api.example.com/swagger-ui.html |
| 生产环境 | http://api.example.com/swagger-ui.html |

### 5.2 文档导出

支持导出格式：
- OpenAPI JSON (`/v3/api-docs`)
- OpenAPI YAML (`/v3/api-docs.yaml`)
- Markdown文档（通过插件生成）

### 5.3 角色权限

| 角色 | 权限 |
|------|------|
| 开发人员 | 完整文档访问 + 在线调试 |
| 测试人员 | 完整文档访问 + 在线调试 |
| 产品人员 | 只读文档访问 |
| 外部用户 | 受限文档访问 |

## 六、文档质量保障

### 6.1 文档校验机制

| 校验项 | 说明 | 工具 |
|--------|------|------|
| 接口可达性 | 验证接口是否可访问 | SpringDoc + MockMvc |
| 参数完整性 | 检查必填参数是否齐全 | Bean Validation |
| 响应一致性 | 验证响应结构与文档一致 | OpenAPI Validator |

### 6.2 文档同步检查

- 代码提交时自动检查注解完整性
- CI/CD流程中验证文档生成
- 定期检查文档与实际接口一致性

### 6.3 文档评审流程

```
API设计 → 文档初稿 → 团队评审 → 代码实现 → 文档更新 → 最终发布
     ↓                     ↓
  架构师审核          前后端评审
```

## 七、工具链集成

### 7.1 核心工具

| 工具 | 版本 | 用途 |
|------|------|------|
| SpringDoc OpenAPI | 2.3.0 | API文档自动生成 |
| Swagger UI | 集成版 | 文档可视化展示 |
| OpenAPI Generator | 7.2.0 | 客户端代码生成 |

### 7.2 CI/CD集成

```yaml
# GitHub Actions 文档检查步骤
- name: Validate OpenAPI spec
  run: |
    curl -s http://localhost:8080/v3/api-docs | jq .
    # 检查必要字段是否存在
```

### 7.3 客户端代码生成

```bash
# 生成前端API调用代码
npx @openapitools/openapi-generator-cli generate \
  -i http://localhost:8080/v3/api-docs \
  -g typescript-axios \
  -o frontend/src/api/
```

## 八、规范执行与监督

### 8.1 规范培训

1. 新成员入职培训
2. 定期规范更新培训
3. 代码审查标准讲解

### 8.2 监督机制

1. CI/CD强制检查注解完整性
2. Code Review检查文档注解
3. 定期文档质量评估

---

**版本**: v1.0  
**生效日期**: 2024年1月  
**维护人**: 架构组