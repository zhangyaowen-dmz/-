
# API 规范

## 基本约定

### 协议
- 使用 HTTP/HTTPS
- API 路径统一前缀：`/api`

### 版本控制
- URL 路径版本：`/api/v1/users`

### 字符编码
- 请求和响应均使用 UTF-8 编码

### 数据格式
- 请求体：JSON
- 响应体：JSON

## 请求规范

### HTTP 方法

| 方法 | 用途 |
| :--- | :--- |
| GET | 查询资源 |
| POST | 创建资源 |
| PUT | 更新资源（完整） |
| PATCH | 更新资源（部分） |
| DELETE | 删除资源 |

### 请求头

| 字段 | 必填 | 说明 |
| :--- | :--- | :--- |
| Content-Type | 是 | `application/json` |
| Authorization | 否 | Bearer Token |

### 分页参数

| 参数名 | 类型 | 默认值 | 说明 |
| :--- | :--- | :--- | :--- |
| page | int | 1 | 页码 |
| size | int | 10 | 每页数量 |
| sort | string | - | 排序字段 |

## 响应规范

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1704067200000
}
```

| 字段 | 类型 | 说明 |
| :--- | :--- | :--- |
| code | int | 状态码 |
| message | string | 提示信息 |
| data | any | 响应数据 |
| timestamp | long | 时间戳 |

### 状态码

| 状态码 | 说明 |
| :--- | :--- |
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

### 分页响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [],
    "totalElements": 100,
    "totalPages": 10,
    "size": 10,
    "number": 0
  },
  "timestamp": 1704067200000
}
```

## 认证规范

### Token 类型
- JWT (JSON Web Token)

### Token 格式

```
Authorization: Bearer <access_token>
```

### Token 过期处理
- Access Token 过期：返回 401，前端跳转登录
- Refresh Token 过期：重新登录

## 错误处理

### 错误响应格式

```json
{
  "code": 400,
  "message": "参数校验失败",
  "data": {
    "username": "用户名不能为空",
    "password": "密码不能为空"
  },
  "timestamp": 1704067200000
}
```

## API 示例

### 用户登录

**请求**
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 86400000,
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "email": "admin@example.com",
      "phone": "13800138000"
    }
  },
  "timestamp": 1704067200000
}
```

### 获取用户列表

**请求**
```
GET /api/users?page=1&size=10
Authorization: Bearer <token>
```

**响应**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "status": 1,
        "createdAt": "2024-01-01 10:00:00",
        "updatedAt": "2024-01-01 10:00:00"
      }
    ],
    "totalElements": 100,
    "totalPages": 10,
    "size": 10,
    "number": 0
  },
  "timestamp": 1704067200000
}
```

### 创建用户

**请求**
```
POST /api/users
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "newuser",
  "password": "123456",
  "nickname": "新用户",
  "email": "newuser@example.com",
  "phone": "13800138001"
}
```

**响应**
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 2,
    "username": "newuser",
    "nickname": "新用户",
    "email": "newuser@example.com",
    "phone": "13800138001",
    "status": 1,
    "createdAt": "2024-01-02 10:00:00",
    "updatedAt": "2024-01-02 10:00:00"
  },
  "timestamp": 1704067200000
}
```

### 更新用户

**请求**
```
PUT /api/users/2
Authorization: Bearer <token>
Content-Type: application/json

{
  "nickname": "更新后的用户",
  "email": "updated@example.com"
}
```

**响应**
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 2,
    "username": "newuser",
    "nickname": "更新后的用户",
    "email": "updated@example.com",
    "phone": "13800138001",
    "status": 1,
    "createdAt": "2024-01-02 10:00:00",
    "updatedAt": "2024-01-03 10:00:00"
  },
  "timestamp": 1704067200000
}
```

### 删除用户

**请求**
```
DELETE /api/users/2
Authorization: Bearer <token>
```

**响应**
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": 1704067200000
}
```
