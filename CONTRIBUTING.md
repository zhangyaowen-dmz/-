# 贡献指南

## 一、提交代码前

### 1.1 环境准备
- 确保本地环境已正确配置（Java 21, Maven, Node.js）
- 确保代码通过所有检查

### 1.2 代码规范
- 遵循项目代码规范（见 docs/code-style.md）
- 使用 ESLint/Prettier 检查前端代码
- 使用 Checkstyle 检查后端代码

## 二、分支管理

### 2.1 创建分支
```bash
# 从 develop 分支创建 feature 分支
git checkout develop
git pull origin develop
git checkout -b feature/{module}-{feature}
```

### 2.2 分支命名规范
- `feature/{module}-{description}` - 新功能
- `hotfix/{issue-description}` - 紧急修复
- `release/{version}` - 版本发布

## 三、提交规范

### 3.1 提交信息格式
```
<type>(<scope>): <short description>

<detailed description (optional)>

<related issues>
```

### 3.2 类型说明
| 类型 | 说明 |
|------|------|
| `feat` | 新增功能 |
| `fix` | 修复 bug |
| `docs` | 文档更新 |
| `style` | 代码格式 |
| `refactor` | 代码重构 |
| `test` | 测试相关 |
| `chore` | 构建/工具更新 |
| `perf` | 性能优化 |

### 3.3 提交示例
```
feat(user): add user registration API

- 添加用户注册接口 /api/users/register
- 添加邮箱验证逻辑
- 更新用户创建服务

Fixes #123
```

## 四、创建 PR

### 4.1 PR 标题格式
```
<type>(<scope>): <description>
```

### 4.2 PR 描述内容
- 变更说明
- 测试方法
- 相关 issue 链接
- 截图（如果涉及 UI 变更）

### 4.3 审核流程
1. 创建 PR
2. 自动检查（CI/CD）
3. 代码审核（至少 1 位审核人）
4. 修复反馈问题
5. 合并到目标分支

## 五、代码审核

### 5.1 审核检查项
- [ ] 代码符合项目规范
- [ ] 代码注释完整
- [ ] 单元测试覆盖核心逻辑
- [ ] CI/CD 流水线通过
- [ ] SonarQube 质量门禁通过

### 5.2 审核反馈
- 使用 GitHub 评论功能提供反馈
- 明确指出问题位置和建议
- 保持专业和尊重的态度

## 六、合并代码

### 6.1 合并条件
- 至少 1 位审核人批准
- CI/CD 流水线通过
- 没有未解决的评论

### 6.2 合并策略
- 使用 Squash Merge（功能分支）
- 使用 Rebase Merge（紧急修复）
- 删除源分支

## 七、版本发布

### 7.1 创建 Release
1. 从 develop 创建 release 分支
2. 进行最终测试
3. 合并到 main 分支
4. 打版本标签
5. 部署到生产环境

### 7.2 版本号规范
- `v{major}.{minor}.{patch}`
- 主版本：不兼容的 API 变更
- 次版本：向后兼容的功能新增
- 修订版本：向后兼容的问题修复

## 八、问题反馈

### 8.1 报告 Bug
- 使用 GitHub Issues
- 提供详细的复现步骤
- 包含环境信息
- 附上截图或日志

### 8.2 功能请求
- 描述需求背景
- 说明预期行为
- 提供使用场景

---

感谢您的贡献！