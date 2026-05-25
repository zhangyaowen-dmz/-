# 项目架构优化 - 产品需求文档

## Overview
- **Summary**: 针对现有Spring Boot + Vue3项目模板进行架构优化，包括安全性增强、开发效率提升和基础设施完善
- **Purpose**: 提升项目安全性、开发便利性和可维护性，为中小信息化项目提供更完善的技术基座
- **Target Users**: 开发团队成员、架构师、运维人员

## Goals
- 增强CORS安全性，限制生产环境域名白名单
- 集成接口限流保护，防止恶意请求攻击
- 自动生成API文档，提升前后端协作效率
- 定制代码生成器，加速CRUD开发
- 实现分布式ID生成，支持水平扩展
- 封装统一分页组件，规范数据查询接口

## Non-Goals (Out of Scope)
- 完整微服务架构改造
- Kubernetes部署配置
- 消息队列集成
- 全链路追踪系统

## Background & Context
- 当前项目基于Spring Boot 3.4 + Vue3 + TypeScript
- 已具备基础的前后端分离架构
- 需要增强安全性和开发效率
- 为未来业务扩展预留基础设施

## Functional Requirements
- **FR-1**: CORS配置支持环境差异化，生产环境限制具体域名
- **FR-2**: 接口限流保护，支持配置限流规则
- **FR-3**: API文档自动生成，支持Swagger UI访问
- **FR-4**: 代码生成器支持实体、DTO、Mapper、Service一键生成
- **FR-5**: 分布式ID生成服务，支持雪花算法
- **FR-6**: 统一分页组件，封装分页请求和响应DTO

## Non-Functional Requirements
- **NFR-1**: 限流响应时间 < 10ms
- **NFR-2**: API文档更新实时同步
- **NFR-3**: 代码生成器模板可配置
- **NFR-4**: 分布式ID唯一性保证

## Constraints
- **Technical**: Spring Boot 3.4+，Java 21
- **Business**: 中小项目规模，团队人数2-5人
- **Dependencies**: Sentinel/Resilience4j, SpringDoc OpenAPI, MyBatis-Plus Generator

## Assumptions
- 开发环境已配置Maven和Java 21
- Docker环境可用
- Redis服务已部署

## Acceptance Criteria

### AC-1: CORS生产环境配置收紧
- **Given**: 应用运行在生产环境
- **When**: 前端发起跨域请求
- **Then**: 仅白名单域名可访问，其他域名返回403
- **Verification**: `programmatic`
- **Notes**: 通过配置文件管理域名白名单

### AC-2: 接口限流功能
- **Given**: 接口配置了限流规则
- **When**: 请求频率超过阈值
- **Then**: 返回限流错误信息(429)
- **Verification**: `programmatic`

### AC-3: API文档自动生成
- **Given**: 启动Spring Boot应用
- **When**: 访问/swagger-ui.html
- **Then**: 显示完整的API文档界面
- **Verification**: `human-judgment`

### AC-4: 代码生成器
- **Given**: 配置数据库连接和表名
- **When**: 执行Maven代码生成命令
- **Then**: 生成Entity、DTO、Mapper、Service文件
- **Verification**: `human-judgment`

### AC-5: 分布式ID生成
- **Given**: 调用ID生成服务
- **When**: 多次调用
- **Then**: 返回唯一的64位Long类型ID
- **Verification**: `programmatic`

### AC-6: 统一分页组件
- **Given**: 调用分页查询接口
- **When**: 传入分页参数
- **Then**: 返回统一格式的分页结果
- **Verification**: `programmatic`

## Open Questions
- [ ] Sentinel vs Resilience4j选型确认
- [ ] 代码生成器模板样式确认