# 测试架构设计 - 产品需求文档

## Overview
- **Summary**: 设计完整的测试体系，包括单元测试、集成测试和端到端测试，确保代码质量和系统稳定性
- **Purpose**: 建立规范化的测试流程，保障代码质量，支持持续集成和交付
- **Target Users**: 开发团队、测试团队、运维团队

## Goals
- 建立分层测试体系（单元测试、集成测试、E2E测试）
- 配置测试覆盖率检查
- 提供Mock支持和测试工具集
- 集成到CI/CD流水线

## Non-Goals (Out of Scope)
- 完整的自动化测试平台（如TestLink）
- 性能测试和压力测试
- 安全渗透测试

## Background & Context
当前项目仅有基础的spring-boot-starter-test依赖，无任何测试文件。需要建立完整的测试架构来保障代码质量。

## 测试分层架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        测试金字塔                               │
│                                                                 │
│    ┌─────────────────┐                                          │
│    │   E2E 测试      │  (少量，覆盖核心业务流程)                  │
│    └────────┬────────┘                                          │
│             │                                                   │
│    ┌────────▼────────┐                                          │
│    │  集成测试        │  (中等数量，测试组件协作)                  │
│    └────────┬────────┘                                          │
│             │                                                   │
│    ┌────────▼────────┐                                          │
│    │  单元测试        │  (大量，测试单个组件)                     │
│    └─────────────────┘                                          │
│                                                                 │
│  比例: 单元测试 > 集成测试 > E2E测试                              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

## 测试类型定义

### 1. 单元测试 (Unit Test)
- **范围**: 单个方法/类
- **隔离性**: 完全隔离外部依赖（使用Mock）
- **目的**: 验证业务逻辑正确性
- **执行速度**: 极快（毫秒级）
- **覆盖率目标**: 核心逻辑 ≥80%

### 2. 集成测试 (Integration Test)
- **范围**: 多个组件协作（Service + Repository + Database）
- **隔离性**: 部分隔离，使用真实数据库（H2内存库）
- **目的**: 验证组件交互正确性
- **执行速度**: 中等（秒级）
- **覆盖率目标**: 核心流程 ≥60%

### 3. E2E测试 (End-to-End Test)
- **范围**: 完整业务流程（Controller + Service + Repository）
- **隔离性**: 最小隔离，模拟真实请求
- **目的**: 验证端到端业务流程
- **执行速度**: 较慢（分钟级）
- **覆盖率目标**: 核心场景 ≥30%

## 技术选型

| 层级 | 工具 | 说明 |
|------|------|------|
| **测试框架** | JUnit 5 | 单元测试和集成测试框架 |
| **Mock工具** | Mockito | Mock外部依赖 |
| **断言库** | AssertJ | 更友好的断言语法 |
| **集成测试** | Spring Boot Test | Spring Boot集成测试支持 |
| **内存数据库** | H2 | 测试用内存数据库 |
| **代码覆盖率** | JaCoCo | 代码覆盖率分析 |
| **API测试** | RestAssured | API端到端测试 |

## Functional Requirements

### FR-1: 单元测试支持
- 提供Mock能力隔离外部依赖
- 支持参数化测试
- 支持测试生命周期管理

### FR-2: 集成测试支持
- 使用H2内存数据库进行测试
- 自动创建和清理测试数据
- 支持事务回滚

### FR-3: E2E测试支持
- 模拟HTTP请求测试Controller
- 验证API响应结构和状态码

### FR-4: 测试覆盖率检查
- 生成覆盖率报告
- 设置覆盖率阈值
- 集成到CI流水线

## Non-Functional Requirements
- **NFR-1**: 单元测试执行时间 < 30秒
- **NFR-2**: 集成测试执行时间 < 5分钟
- **NFR-3**: 核心代码覆盖率 ≥70%

## Constraints
- **Technical**: Java 21, Spring Boot 3.4+, JUnit 5
- **Business**: 中小项目，测试资源有限

## Acceptance Criteria

### AC-1: 单元测试框架
- **Given**: 开发人员编写单元测试
- **When**: 运行测试
- **Then**: 测试正确执行并给出清晰的失败信息
- **Verification**: `programmatic`

### AC-2: 集成测试
- **Given**: 开发人员编写集成测试
- **When**: 运行测试
- **Then**: H2数据库自动初始化，测试完成后数据清理
- **Verification**: `programmatic`

### AC-3: 代码覆盖率
- **Given**: 运行测试
- **When**: 生成覆盖率报告
- **Then**: 报告包含各模块覆盖率统计
- **Verification**: `human-judgement`

## 测试目录结构

```
backend/src/test/java/com/example/
├── controller/          # Controller层测试（E2E）
│   ├── AuthControllerTest.java
│   └── UserControllerTest.java
├── service/             # Service层测试（单元+集成）
│   ├── UserServiceTest.java
│   └── impl/
├── mapper/              # Mapper层测试（集成）
│   └── UserMapperTest.java
├── config/              # 配置类测试
│   └── ConfigValidatorTest.java
├── util/                # 工具类测试
│   └── SnowflakeIdGeneratorTest.java
└── BaseTest.java        # 基础测试类（共享配置）
```

## 测试配置说明

### 测试数据库配置
- 使用H2内存数据库
- 自动运行Flyway迁移脚本
- 测试完成后自动清理

### Mock配置
- Mockito注解支持
- Spring MockBean支持
- 自定义Mock数据工厂

## Open Questions
- [ ] 是否需要引入契约测试（Pact/OpenFeign）？
- [ ] 是否需要接口测试工具（Postman/Newman）集成？
- [ ] 是否需要测试数据生成器（如JavaFaker）？