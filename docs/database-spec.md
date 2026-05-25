
# 数据库规范

## 数据库选择

- 主数据库：MySQL 8.0+
- 缓存：Redis 7.x

## 命名规范

### 数据库名
- 小写英文，下划线分隔
- 格式：`{project}_db`
- 示例：`example_db`

### 表名
- 小写英文，下划线分隔
- 前缀：`sys_`（系统表），`biz_`（业务表）
- 示例：`sys_user`, `biz_order`

### 字段名
- 小写英文，下划线分隔
- 避免使用 SQL 保留字
- 示例：`user_name`, `created_at`

### 索引名
- 前缀：`idx_`（普通索引），`uk_`（唯一索引），`pk_`（主键）
- 格式：`{prefix}_{table_name}_{column_name}`
- 示例：`idx_sys_user_username`, `uk_sys_user_email`

## 字段类型

### 主键
- 使用 `BIGINT AUTO_INCREMENT`
- 命名：`id`

### 字符串
- 用户名/密码：`VARCHAR(50)`
- 邮箱：`VARCHAR(100)`
- 手机号：`VARCHAR(20)`
- 普通文本：`VARCHAR(255)`
- 长文本：`TEXT` 或 `LONGTEXT`

### 数值
- 整数：`INT` 或 `BIGINT`
- 小数：`DECIMAL(10,2)`
- 状态：`TINYINT`

### 日期时间
- 创建时间：`DATETIME`，默认 `CURRENT_TIMESTAMP`
- 更新时间：`DATETIME`，默认 `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`

## 表结构规范

### 必选字段

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| id | BIGINT | 主键 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 状态字段

| 状态值 | 说明 |
| :--- | :--- |
| 0 | 禁用/删除 |
| 1 | 启用/正常 |

### 示例表结构

```sql
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用，1启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

## 索引规范

### 主键索引
- 每张表必须有主键
- 优先使用自增主键

### 唯一索引
- 唯一约束字段必须创建唯一索引
- 示例：用户名、邮箱、手机号

### 普通索引
- 查询条件字段创建索引
- 外键字段创建索引
- 避免过多索引（影响写入性能）

## SQL 编写规范

### 禁止操作
- 禁止使用 `SELECT *`
- 禁止使用 `LIMIT 1` 替代 `EXISTS`
- 禁止在 WHERE 子句中使用函数（导致索引失效）

### 参数化查询
- 使用预编译语句
- 避免 SQL 注入

### 关联查询
- 避免多表 JOIN（超过 3 张表）
- 使用 JOIN 替代子查询

### 分页查询
- 使用 `LIMIT offset, size`
- 大偏移量使用键值分页

### 示例

**正确**
```sql
SELECT id, username, nickname 
FROM sys_user 
WHERE status = 1 
ORDER BY created_at DESC 
LIMIT 0, 10;
```

**错误**
```sql
SELECT * FROM sys_user WHERE status = 1;
```

## 事务规范

### 事务边界
- 最小化事务范围
- 避免在事务中进行 IO 操作

### 事务隔离级别
- 默认使用 `READ COMMITTED`

### 回滚策略
- 业务异常必须回滚
- 资源异常必须回滚

## 数据迁移

### 迁移工具
- 使用 Flyway 或 Liquibase
- 迁移脚本按版本管理

### 脚本命名
- 格式：`V{version}_{description}.sql`
- 示例：`V1_0_0_create_user_table.sql`

### 注意事项
- 迁移脚本必须可重复执行
- 备份数据后再执行迁移

## 备份与恢复

### 备份策略
- 每日全量备份
- 每小时增量备份

### 备份存储
- 异地存储
- 保留 30 天备份

### 恢复测试
- 定期进行恢复测试
- 确保备份可用
