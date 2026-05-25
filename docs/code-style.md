# 项目代码规范体系

## 一、概述

本规范旨在统一项目代码风格，提高代码质量和团队协作效率。涵盖前端、后端、API接口和数据库设计四个维度。

## 二、前端代码规范

### 2.1 ESLint 配置

#### 规则说明

| 规则 | 说明 |
|------|------|
| `no-unused-vars` | 禁止未使用的变量 |
| `no-console` | 禁止console.log |
| `no-debugger` | 禁止debugger |
| `prefer-const` | 优先使用const |
| `semi` | 强制使用分号 |
| `quotes` | 使用单引号 |

#### .eslintrc.cjs 配置

```javascript
module.exports = {
  root: true,
  env: {
    browser: true,
    es2021: true,
    node: true
  },
  extends: [
    'eslint:recommended',
    'plugin:vue/vue3-essential',
    '@vue/typescript/recommended'
  ],
  parserOptions: {
    ecmaVersion: 'latest',
    parser: '@typescript-eslint/parser'
  },
  plugins: ['vue', '@typescript-eslint'],
  rules: {
    'no-unused-vars': 'error',
    'no-console': 'warn',
    'no-debugger': 'error',
    'prefer-const': 'error',
    'semi': ['error', 'always'],
    'quotes': ['error', 'single'],
    'vue/multi-word-component-names': 'off'
  }
}
```

### 2.2 Prettier 配置

#### .prettierrc 配置

```json
{
  "printWidth": 100,
  "tabWidth": 2,
  "useTabs": false,
  "semi": true,
  "singleQuote": true,
  "trailingComma": "es5",
  "bracketSpacing": true,
  "arrowParens": "always",
  "endOfLine": "lf"
}
```

### 2.3 Vue 组件规范

#### 组件命名
- 组件名称使用 PascalCase
- 文件名与组件名保持一致
- 公共组件放在 `src/components/`
- 页面组件放在 `src/views/`

#### 模板规范
- 标签属性排序：`id` → `class` → `:prop` → `@event`
- 指令缩写：`v-bind` → `:`, `v-on` → `@`
- 避免在模板中使用复杂表达式

#### 脚本规范
- 使用 Composition API
- 按顺序组织代码：`import` → `defineProps` → `defineEmits` → `ref/reactive` → `computed` → `watch` → `onMounted`

### 2.4 TypeScript 规范

- 使用 `interface` 定义对象类型
- 使用 `type` 定义联合类型或别名
- 明确指定函数返回类型
- 使用 `const` 替代 `let` 当值不改变时

## 三、后端代码规范

### 3.1 Java 编码规范

#### 命名规则
- 类名：PascalCase
- 方法名：camelCase
- 变量名：camelCase
- 常量名：UPPER_CASE_WITH_UNDERSCORES
- 包名：全小写

#### 文件结构
```
backend/src/main/java/com/example/
├── controller/     # REST控制器
├── service/        # 业务逻辑
├── mapper/         # 数据访问
├── entity/         # 数据库实体
├── dto/            # 数据传输对象
├── config/         # 配置类
└── exception/      # 异常处理
```

#### 代码风格
- 缩进：4个空格
- 行宽：120字符
- 大括号：与语句同行
- 空行：方法间空一行，逻辑块间空一行

### 3.2 Checkstyle 配置

```xml
<?xml version="1.0"?>
<!DOCTYPE module PUBLIC "-//Checkstyle//DTD Checkstyle Configuration 1.3//EN"
    "https://checkstyle.org/dtds/configuration_1_3.dtd">

<module name="Checker">
    <property name="charset" value="UTF-8"/>
    <property name="severity" value="error"/>
    
    <module name="TreeWalker">
        <module name="PackageName"/>
        <module name="TypeName"/>
        <module name="MethodName"/>
        <module name="VariableName"/>
        <module name="ConstantName"/>
        <module name="LineLength">
            <property name="max" value="120"/>
        </module>
        <module name="Indentation"/>
        <module name="EmptyBlock"/>
        <module name="RightCurly"/>
        <module name="LeftCurly"/>
        <module name="WhitespaceAround"/>
        <module name="UnusedImports"/>
        <module name="MissingJavadocMethod">
            <property name="scope" value="public"/>
        </module>
    </module>
</module>
```

### 3.3 日志规范

- 使用 SLF4J 接口
- 日志级别：DEBUG < INFO < WARN < ERROR
- 日志格式：`[时间] [线程] [环境] [traceId] [级别] [类名] - 消息`
- 避免在循环中记录日志

## 四、API 接口规范

### 4.1 RESTful 设计原则

#### 资源命名
- 使用名词表示资源
- 复数形式：`/users` 而非 `/user`
- 避免动词：`/api/users` 而非 `/api/getUsers`

#### HTTP 方法
| 方法 | 用途 | 示例 |
|------|------|------|
| GET | 查询资源 | `GET /api/users` |
| POST | 创建资源 | `POST /api/users` |
| PUT | 更新资源 | `PUT /api/users/{id}` |
| DELETE | 删除资源 | `DELETE /api/users/{id}` |

#### 状态码
| 状态码 | 含义 |
|--------|------|
| 200 | 请求成功 |
| 201 | 创建成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

### 4.2 响应格式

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
  "message": "参数错误",
  "data": null,
  "timestamp": 1704067200000
}
```

### 4.3 参数规范

#### 查询参数
- 分页：`pageNum`、`pageSize`
- 搜索：`keyword`
- 排序：`sortBy`、`sortOrder`

#### 请求头
- 认证：`Authorization: Bearer xxx`
- 追踪：`X-Trace-Id`
- 环境：`X-Environment`

## 五、数据库设计规范

### 5.1 命名规则

#### 表命名
- 使用小写 + 下划线
- 前缀：`sys_`（系统表）、`biz_`（业务表）
- 示例：`sys_user`、`biz_order`

#### 字段命名
- 使用小写 + 下划线
- 主键：`id`
- 外键：`xxx_id`（如 `user_id`）
- 时间字段：`created_at`、`updated_at`

#### 索引命名
- 主键索引：`PRIMARY`
- 普通索引：`idx_表名_字段名`
- 唯一索引：`uk_表名_字段名`
- 复合索引：`idx_表名_字段1_字段2`

### 5.2 字段类型规范

| 字段类型 | 使用场景 | 示例 |
|----------|----------|------|
| BIGINT | 主键、外键 | id, user_id |
| VARCHAR | 字符串（长度<500） | username, email |
| TEXT | 长文本 | content, description |
| INT | 数字（<20亿） | status, sort_order |
| DECIMAL | 精确数值 | amount, price |
| DATETIME | 时间戳 | created_at, updated_at |
| BOOLEAN | 布尔值 | is_deleted, is_active |

### 5.3 索引策略

#### 必加索引
- 主键字段
- 外键字段
- 常用查询字段（如 `username`、`email`）
- 联合查询条件字段

#### 索引优化原则
- 避免过宽索引（只包含必要字段）
- 避免重复索引
- 定期分析索引使用情况
- 删除未使用的索引

### 5.4 表结构示例

```sql
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
```

## 六、自动化检查配置

### 6.1 前端检查

```bash
# package.json 脚本
{
  "scripts": {
    "lint": "eslint . --ext .vue,.js,.ts",
    "lint:fix": "eslint . --ext .vue,.js,.ts --fix",
    "format": "prettier --write .",
    "format:check": "prettier --check ."
  }
}
```

### 6.2 后端检查

```xml
<!-- pom.xml 添加 Checkstyle 插件 -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.3.0</version>
    <configuration>
        <configLocation>checkstyle.xml</configLocation>
        <failOnViolation>true</failOnViolation>
    </configuration>
</plugin>
```

### 6.3 CI/CD 集成

```yaml
# GitHub Actions 添加检查步骤
- name: Frontend Lint
  run: npm run lint
  working-directory: frontend

- name: Backend Checkstyle
  run: mvn checkstyle:check
  working-directory: backend
```

## 七、规范执行流程

```
代码编写 → 本地检查 → 提交代码 → CI检查 → 代码审查 → 合并
     ↓              ↓               ↓
  ESLint/Prettier  检查失败     检查失败
  Checkstyle       修复代码     修复代码
```

## 八、团队培训与监督

### 培训内容
1. 代码规范文档学习
2. 检查工具使用培训
3. 代码审查标准讲解

### 监督机制
1. CI/CD 强制检查
2. Code Review 检查清单
3. 定期代码质量报告
4. 规范执行情况统计

---

**版本**: v1.0  
**生效日期**: 2024年1月  
**维护人**: 架构组