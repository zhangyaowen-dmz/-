# GitHub 仓库创建与代码上传指南

## 第一步：注册 GitHub 账号

### 1.1 访问 GitHub 注册页面

打开浏览器访问：**https://github.com/join**

### 1.2 填写注册信息

1. **Enter your email**: `dmzvivian@163.com`（您提供的邮箱）
2. **Create a password**: 设置密码（建议使用强密码）
3. **Enter a username**: 选择一个用户名（例如：`zhangyaowen`）
4. **Verify your account**: 完成人机验证
5. **点击 Create account**

### 1.3 验证邮箱

1. 登录您邮箱 `dmzvivian@163.com`
2. 查找 GitHub 发送的验证邮件
3. 点击邮件中的验证链接

### 1.4 完成注册

验证成功后，您的 GitHub 账号就创建好了！

---

## 第二步：创建代码仓库

### 2.1 登录 GitHub

访问 **https://github.com** 并登录

### 2.2 创建新仓库

1. 点击右上角的 **"+"** 图标
2. 选择 **"New repository"**

### 2.3 配置仓库信息

在创建仓库页面填写以下信息：

| 配置项 | 值 | 说明 |
|--------|-----|------|
| **Repository name** | `张耀文代码数据仓库` | 仓库名称 |
| **Description** | `AI项目模板 - Spring Boot 3.4 + Vue 3 + TypeScript 企业级开发模板` | 仓库描述 |
| **Owner** | 您的用户名 | 默认是您的账号 |
| **Public/Private** | **Public**（推荐） | 公共仓库 |
| **Initialize this repository with** | ✅ Add a README file | 可选，建议勾选 |

### 2.4 创建仓库

点击 **"Create repository"** 按钮

### 2.5 复制仓库地址

创建成功后，页面会显示仓库地址，类似：

```
https://github.com/您的用户名/张耀文代码数据仓库.git
```

或者使用 SSH 地址：

```
git@github.com:您的用户名/张耀文代码数据仓库.git
```

---

## 第三步：配置 Git（本地）

### 3.1 安装 Git（如果还没安装）

下载链接：**https://git-scm.com/download/win**

安装时选择默认配置即可。

### 3.2 配置用户名和邮箱

打开 PowerShell 或 Git Bash，执行：

```powershell
# 配置用户名（改成您的GitHub用户名）
git config --global user.name "您的GitHub用户名"

# 配置邮箱（使用您注册GitHub的邮箱）
git config --global user.email "dmzvivian@163.com"

# 验证配置
git config --global user.name
git config --global user.email
```

### 3.3 生成 SSH 密钥（可选但推荐）

```powershell
ssh-keygen -t rsa -C "dmzvivian@163.com"
```

按回车接受默认路径，设置密码（可选）。

查看生成的公钥：

```powershell
cat ~/.ssh/id_rsa.pub
```

复制公钥内容，添加到 GitHub：

1. 登录 GitHub
2. 点击头像 → **Settings**
3. 左侧菜单选择 **SSH and GPG keys**
4. 点击 **New SSH key**
5. 粘贴公钥内容，添加标题（任意）

---

## 第四步：上传代码

### 4.1 进入项目目录

```powershell
cd "c:\Users\idian\Documents\系统原型\AI开发\AI项目模板"
```

### 4.2 添加所有文件到 Git

```powershell
git add .
```

### 4.3 创建提交

```powershell
git commit -m "Initial commit: AI项目模板 - Spring Boot 3.4 + Vue 3 + TypeScript"
```

### 4.4 添加远程仓库

将下面的 `您的用户名` 替换为您注册 GitHub 时使用的用户名：

```powershell
git remote add origin https://github.com/您的用户名/张耀文代码数据仓库.git
```

或者使用 SSH 地址（需要先配置 SSH 密钥）：

```powershell
git remote add origin git@github.com:您的用户名/张耀文代码数据仓库.git
```

### 4.5 推送到 GitHub

```powershell
git branch -M main
git push -u origin main
```

### 4.6 输入凭证

如果是 HTTPS 方式，会提示输入 GitHub 用户名和密码（或 Personal Access Token）。

如果是 SSH 方式，只需输入 SSH 密钥的密码（如果有设置）。

---

## 第五步：验证上传成功

1. 打开浏览器访问：`https://github.com/您的用户名/张耀文代码数据仓库`
2. 查看是否显示项目文件
3. 确认 README.md 显示正常

---

## 常见问题

### Q1: 推送失败，提示权限问题？

**原因**：未配置 SSH 密钥或凭证不正确

**解决方案**：
- 方法1：使用 HTTPS 方式，输入正确的 GitHub 密码（或 Personal Access Token）
- 方法2：配置 SSH 密钥，使用 SSH 地址

### Q2: 忘记 GitHub 密码怎么办？

访问：**https://github.com/password_reset**

### Q3: 如何生成 Personal Access Token？

1. GitHub 右上角点击头像 → **Settings**
2. 左侧菜单选择 **Developer settings**
3. 选择 **Personal access tokens** → **Tokens (classic)**
4. 点击 **Generate new token**
5. 设置名称和过期时间，勾选 `repo` 权限
6. 点击 **Generate token** 并复制令牌

### Q4: 推送时提示 "support for password authentication was removed"？

GitHub 已不再支持密码认证，需要使用 **Personal Access Token**。

推送时：
- 用户名：输入您的 GitHub 用户名
- 密码：输入 Personal Access Token（不是密码）

### Q5: 如何更新代码？

```powershell
git add .
git commit -m "更新说明"
git push
```

---

## GitHub 常用操作

### 查看仓库信息

```powershell
git remote -v
```

### 查看提交历史

```powershell
git log
```

### 创建新分支

```powershell
git checkout -b feature-branch
```

### 切换分支

```powershell
git checkout main
```

### 合并分支

```powershell
git checkout main
git merge feature-branch
```

---

## 推荐的 GitHub 浏览器插件

1. **GitHub Dark Mode** - 深色主题
2. **Octotree** - 树形文件浏览器
3. **GitHub Cheat Sheet** - GitHub 快捷键

---

## 帮助与支持

- GitHub 官方文档：https://docs.github.com/cn
- Git 教程：https://git-scm.com/book/zh/v2
- GitHub 社区：https://github.com/community

---

## 下一步建议

1. ✅ 立即注册 GitHub 账号
2. ✅ 创建仓库 "张耀文代码数据仓库"
3. ✅ 按照指南上传代码
4. ✅ 学习 Git 基本操作
5. ✅ 探索 GitHub 的协作功能（Issues、Pull Requests 等）

祝您使用愉快！🎉
