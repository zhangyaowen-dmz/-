# 项目架构优化 - 实施计划

## [ ] Task 1: CORS生产环境配置收紧
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 修改WebConfig配置，支持环境差异化的域名白名单
  - 在各环境配置文件中添加allowed-origins配置
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-1.1: 开发环境允许所有域名，生产环境仅允许白名单域名
  - `human-judgement` TR-1.2: 配置文件结构清晰，便于运维人员维护
- **Notes**: 使用@Value注解读取配置，默认允许所有域名用于开发环境

## [ ] Task 2: 集成SpringDoc OpenAPI文档
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 添加SpringDoc OpenAPI依赖
  - 创建OpenAPI配置类
  - 为Controller添加API注解
- **Acceptance Criteria Addressed**: [AC-3]
- **Test Requirements**:
  - `programmatic` TR-2.1: 启动应用后可访问/swagger-ui.html
  - `human-judgement` TR-2.2: API文档包含所有接口，参数描述清晰
- **Notes**: 选择springdoc-openapi-starter-webmvc-ui适配Spring Boot 3

## [x] Task 3: 集成Resilience4j接口限流
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 添加Resilience4j依赖（选择Resilience4j因其轻量且无额外依赖）
  - 配置RateLimiter限流规则
  - 创建限流拦截器或注解
- **Acceptance Criteria Addressed**: [AC-2]
- **Test Requirements**:
  - `programmatic` TR-3.1: 超过限流阈值返回429状态码
  - `programmatic` TR-3.2: 在阈值内正常响应
- **Notes**: 使用注解方式简化限流配置

## [x] Task 4: 统一分页组件封装
- **Priority**: P1
- **Depends On**: None
- **Description**: 
  - 创建PageRequest分页请求DTO
  - 创建PageResponse分页响应DTO
  - 添加分页查询示例
- **Acceptance Criteria Addressed**: [AC-6]
- **Test Requirements**:
  - `programmatic` TR-4.1: 分页参数正确传递到MyBatis-Plus
  - `programmatic` TR-4.2: 返回统一格式的分页结果
- **Notes**: 基于MyBatis-Plus的IPage封装

## [x] Task 5: 分布式ID生成器实现
- **Priority**: P1
- **Depends On**: None
- **Description**: 
  - 创建Snowflake雪花算法ID生成器
  - 创建ID生成服务
  - 配置workerId和datacenterId
- **Acceptance Criteria Addressed**: [AC-5]
- **Test Requirements**:
  - `programmatic` TR-5.1: 生成的ID唯一（多线程测试）
  - `programmatic` TR-5.2: ID为64位Long类型
- **Notes**: 使用雪花算法，避免依赖外部服务

## [x] Task 6: MyBatis-Plus代码生成器定制
- **Priority**: P1
- **Depends On**: None
- **Description**: 
  - 配置MyBatis-Plus Generator
  - 定制代码模板（Entity、DTO、Mapper、Service）
  - 添加Maven代码生成命令
- **Acceptance Criteria Addressed**: [AC-4]
- **Test Requirements**:
  - `human-judgement` TR-6.1: 执行mvn mybatis-generator:generate生成完整代码
  - `human-judgement` TR-6.2: 生成的代码符合项目规范
- **Notes**: 使用自定义Velocity模板