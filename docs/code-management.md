# 代码管理体系规范

## 一、概述

本规范旨在建立完整的代码管理体系，确保代码开发过程的可追溯性、可管理性和质量可控性。涵盖版本控制、代码规范、审核流程、质量检查、提交规范和维护机制等方面。

---

## 二、代码版本控制策略

### 2.1 分支策略

采用 Git Flow 变种策略，结合 GitHub Flow 的简化特性：

```
main (生产分支)
  ↓
develop (开发分支)
  ↓
feature/* (功能分支)
  ↓
hotfix/* (紧急修复分支)
```

| 分支类型 | 命名规范 | 用途 | 生命周期 |
|----------|----------|------|----------|
| `main` | - | 生产环境代码 | 永久 |
| `develop` | - | 开发整合分支 | 永久 |
| `feature/*` | `feature/feature-name` | 新功能开发 | 临时 |
| `hotfix/*` | `hotfix/issue-description` | 生产紧急修复 | 临时 |
| `release/*` | `release/x.y.z` | 版本发布准备 | 临时 |

### 2.2 分支管理规则

**main 分支**：
- 仅接受来自 develop 或 hotfix 分支的合并
- 每次合并必须经过代码审核
- 合并后打版本标签

**develop 分支**：
- 所有 feature 分支的目标合并分支
- 保持可构建、可测试状态
- 定期进行集成测试

**feature 分支**：
- 从 develop 分支创建
- 命名格式：`feature/{模块}-{功能描述}`
- 完成后提交 PR 到 develop

**hotfix 分支**：
- 从 main 分支创建
- 修复完成后同时合并到 main 和 develop
- 合并到 main 后立即打版本标签

### 2.3 版本号规范

采用语义化版本控制（Semantic Versioning）：

```
v{主版本}.{次版本}.{修订版本}[-{预发布版本}]
```

| 版本类型 | 说明 | 示例 |
|----------|------|------|
| 主版本 | 不兼容的 API 变更 | v2.0.0 |
| 次版本 | 向后兼容的功能新增 | v1.1.0 |
| 修订版本 | 向后兼容的问题修复 | v1.0.1 |
| 预发布版本 | 测试版本 | v1.0.0-beta.1 |

---

## 三、代码提交规范

### 3.1 提交信息格式

采用 Conventional Commits 规范：

```
<type>(<scope>): <description>

[optional body]

[optional footer(s)]
```

### 3.2 类型说明

| 类型 | 说明 | 示例 |
|------|------|------|
| `feat` | 新增功能 | `feat(user): add login API` |
| `fix` | 修复 bug | `fix(auth): fix token expiration` |
| `docs` | 文档更新 | `docs: update API documentation` |
| `style` | 代码格式调整 | `style: fix indentation` |
| `refactor` | 代码重构 | `refactor: simplify user service` |
| `test` | 测试相关 | `test: add unit tests for login` |
| `chore` | 构建/工具更新 | `chore: update dependencies` |
| `perf` | 性能优化 | `perf: optimize database query` |

### 3.3 提交模板

```
<type>(<scope>): <short description>

<detailed description (optional)>

<related issues (optional)>
- Fixes #123
- Related to #456
```

### 3.4 提交检查

- 单次提交只包含一个逻辑变更
- 提交信息清晰、简洁
- 包含相关 issue 引用

---

## 四、代码审核流程

### 4.1 PR 创建流程

```
创建分支 → 开发代码 → 推送分支 → 创建 PR → 自动检查 → 代码审核 → 合并
```

### 4.2 审核检查清单

**必填检查项**：
- [ ] 代码符合项目规范
- [ ] 代码注释完整
- [ ] 单元测试覆盖核心逻辑
- [ ] CI/CD 流水线通过
- [ ] SonarQube 质量门禁通过

**可选检查项**：
- [ ] 性能影响评估
- [ ] 安全风险评估
- [ ] 文档更新
- [ ] 向后兼容性检查

### 4.3 审核角色

| 角色 | 职责 |
|------|------|
| **作者** | 提交 PR、响应反馈、修复问题 |
| **审核人** | 代码质量检查、逻辑正确性验证 |
| **技术负责人** | 架构合规性、设计合理性审核 |
| **QA** | 功能验证、测试覆盖确认 |

### 4.4 审核标准

- 至少 1 位审核人批准才能合并
- 重大变更需要技术负责人批准
- 禁止自我合并（除非紧急修复且无其他审核人可用）

---

## 五、代码质量检查标准

### 5.1 静态检查

| 工具 | 检查内容 | 配置文件 |
|------|----------|----------|
| ESLint | 前端代码规范 | `.eslintrc.cjs` |
| Prettier | 代码格式化 | `.prettierrc` |
| Checkstyle | 后端代码规范 | `checkstyle.xml` |
| SonarQube | 综合质量分析 | `sonar-project.properties` |

### 5.2 质量阈值

| 指标 | 阈值 |
|------|------|
| 代码覆盖率 | ≥70% |
| 重复代码率 | ≤5% |
| 代码异味密度 | ≤3 per KLOC |
| 安全漏洞 | 0 严重/高危 |
| 技术债务比率 | ≤5% |

### 5.3 CI/CD 检查流程

```
代码提交 → ESLint/Checkstyle → 单元测试 → SonarQube → 构建 → 部署
     ↓              ↓               ↓              ↓
  检查失败       测试失败        质量不达标      构建失败
     ↓              ↓               ↓              ↓
  修复代码      修复测试       优化代码       修复构建
```

---

## 六、代码嵌入规范

### 6.1 文件命名规范

| 文件类型 | 命名规则 | 示例 |
|----------|----------|------|
| Java 类 | PascalCase | `UserService.java` |
| Vue 组件 | PascalCase | `UserList.vue` |
| TypeScript 文件 | camelCase | `userApi.ts` |
| 配置文件 | snake_case | `application-dev.yml` |

### 6.2 目录结构规范

```
backend/src/main/java/com/example/
├── controller/     # REST控制器
├── service/        # 业务逻辑
├── mapper/         # 数据访问
├── entity/         # 数据库实体
├── dto/            # 数据传输对象
├── config/         # 配置类
└── exception/      # 异常处理

frontend/src/
├── components/     # 公共组件
├── views/          # 页面组件
├── api/            # API调用
├── stores/         # 状态管理
├── router/         # 路由配置
└── utils/          # 工具函数
```

### 6.3 代码注释规范

**Java 注释**：
- 类注释：说明类的职责和用途
- 方法注释：说明功能、参数、返回值
- 复杂逻辑注释：说明实现思路

**Vue/TypeScript 注释**：
- 组件注释：说明组件用途和 props
- 函数注释：说明功能和参数
- 类型定义注释：说明类型含义

---

## 七、代码维护机制

### 7.1 Issue 管理

**Issue 分类**：
| 标签 | 说明 |
|------|------|
| `bug` | 功能缺陷 |
| `feature` | 新功能需求 |
| `enhancement` | 功能改进 |
| `documentation` | 文档更新 |
| `question` | 问题咨询 |

**Issue 状态**：
```
待处理 → 进行中 → 待审核 → 已完成 → 已关闭
```

### 7.2 代码归档与清理

- 定期清理已合并的 feature 分支
- 保留 release 分支用于版本追溯
- 定期清理过时的测试数据和日志

### 7.3 知识沉淀

- 技术方案文档归档
- 复杂问题解决记录
- 代码审查经验分享

---

## 八、工具集成

### 8.1 GitHub 配置

**分支保护规则**：
- main 分支：需要 PR、需要审核、需要状态检查通过
- develop 分支：需要 PR、需要审核

**自动化工具**：
- GitHub Actions：CI/CD 流水线
- Dependabot：依赖更新提醒
- CodeQL：安全漏洞扫描

### 8.2 CODEOWNERS 配置

```
# 指定审核人
backend/ @team-backend
frontend/ @team-frontend
docs/ @team-docs
```

---

## 九、执行监督

### 9.1 定期检查

- 每周代码质量报告（SonarQube）
- 每月代码规范执行情况统计
- 季度代码审查质量评估

### 9.2 持续改进

- 根据反馈优化审核流程
- 定期更新代码规范
- 培训新成员

---

**版本**: v1.0  
**生效日期**: 2024年1月  
**维护人**: 架构组