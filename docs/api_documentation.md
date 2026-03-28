# 应用商店 API 接口文档

**版本**: v1.1.0  
**基础URL**: `http://localhost:8080/api`  
**更新日期**: 2026-02-09

---

## 目录

1. [概述](#1-概述)
2. [通用说明](#2-通用说明)
3. [用户认证接口](#3-用户认证接口)
4. [应用管理接口](#4-应用管理接口)
5. [版本管理接口](#5-版本管理接口)
6. [下载服务接口](#6-下载服务接口)
7. [数据模型](#7-数据模型)
8. [错误码说明](#8-错误码说明)

---

## 1. 概述

本文档描述应用商店系统的RESTful API接口规范，供前端开发和第三方集成使用。

### 1.1 技术栈

- 后端框架: Spring Boot 3.x
- 数据库: MySQL 8.0
- ORM: MyBatis-Plus
- 认证: JWT (JSON Web Token)

### 1.2 接口列表

| 模块 | 接口 | 方法 | 认证 | 描述 |
|------|------|------|------|------|
| 用户认证 | /api/user/login | POST | 否 | 用户登录 |
| 用户认证 | /api/user/register | POST | 否 | 用户注册 |
| 应用管理 | /api/apps | GET | 否 | 获取应用列表 |
| 应用管理 | /api/apps/{id} | GET | 否 | 获取应用详情 |
| 应用管理 | /api/apps/categories | GET | 否 | 获取分类列表 |
| 版本管理 | /api/apps/{appId}/versions | GET | 否 | 获取版本列表 |
| 下载服务 | /api/download/{versionId} | GET | 是 | 下载文件 |
| 下载服务 | /api/download/{versionId}/info | GET | 否 | 获取下载信息 |
| 下载服务 | /api/download/history | GET | 是 | 获取下载历史 |

### 1.3 安全机制

- JWT认证：需要认证的接口通过 `Authorization` 请求头或 `token` 查询参数传递JWT令牌
- 接口限流：普通接口60次/分钟，下载接口10次/分钟
- 密码加密：使用MD5+盐值加密存储

---

## 2. 通用说明

### 2.1 请求格式

- Content-Type: `application/json`
- 字符编码: `UTF-8`

### 2.2 认证方式

需要认证的接口支持两种方式传递JWT令牌：

**方式一：请求头（推荐）**
```
Authorization: Bearer <token>
```

**方式二：查询参数**
```
GET /api/download/1?token=<token>
```

### 2.3 响应格式

所有接口返回统一的JSON格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

| 字段 | 类型 | 描述 |
|------|------|------|
| code | Integer | 状态码，200表示成功 |
| message | String | 响应消息 |
| data | Object | 响应数据 |

### 2.4 分页响应格式

分页接口返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 100,
    "page": 1,
    "size": 10,
    "list": []
  }
}
```

---

## 3. 用户认证接口

### 3.1 用户登录

用户登录获取JWT令牌。

**请求**

```
POST /api/user/login
```

**请求体**

```json
{
  "username": "admin",
  "password": "123456"
}
```

| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "userId": 1,
    "username": "admin"
  }
}
```

**错误响应**

```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

**cURL示例**

```bash
curl -X POST "http://localhost:8080/api/user/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

---

### 3.2 用户注册

新用户注册账号。

**请求**

```
POST /api/user/register
```

**请求体**

```json
{
  "username": "newuser",
  "password": "password123",
  "email": "user@example.com"
}
```

| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| username | String | 是 | 用户名（3-20字符） |
| password | String | 是 | 密码（6-20字符） |
| email | String | 否 | 邮箱地址 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "userId": 2,
    "username": "newuser"
  }
}
```

**错误响应**

```json
{
  "code": 400,
  "message": "用户名已存在",
  "data": null
}
```

**cURL示例**

```bash
curl -X POST "http://localhost:8080/api/user/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","password":"password123","email":"user@example.com"}'
```

---

## 4. 应用管理接口

### 4.1 获取应用列表

获取应用列表，支持分页、搜索、筛选和排序。

**请求**

```
GET /api/apps
```

**请求参数**

| 参数 | 类型 | 必填 | 默认值 | 描述 |
|------|------|------|--------|------|
| page | Integer | 否 | 1 | 页码 |
| size | Integer | 否 | 10 | 每页数量 |
| keyword | String | 否 | - | 搜索关键词（匹配应用名称和描述） |
| category | String | 否 | - | 分类筛选 |
| sortBy | String | 否 | updateTime | 排序字段：updateTime/downloads |
| sortOrder | String | 否 | desc | 排序方向：asc/desc |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 8,
    "page": 1,
    "size": 10,
    "list": [
      {
        "id": 1,
        "name": "微信",
        "icon": "/images/apps/wechat.svg",
        "description": "微信是一款跨平台的通讯工具...",
        "category": "社交通讯",
        "developer": "腾讯",
        "systemRequirements": "Windows 7及以上",
        "screenshots": "/images/screenshots/screenshot-1.svg,/images/screenshots/screenshot-2.svg",
        "downloads": 15000000,
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-12-01T10:30:00",
        "latestVersion": "3.9.8"
      }
    ]
  }
}
```

**cURL示例**

```bash
# 基本请求
curl -X GET "http://localhost:8080/api/apps"

# 带参数请求
curl -X GET "http://localhost:8080/api/apps?page=1&size=10&keyword=微信&category=社交通讯&sortBy=downloads&sortOrder=desc"
```

---

### 4.2 获取应用详情

根据应用ID获取详细信息，包含版本列表和快速链接。

**请求**

```
GET /api/apps/{id}
```

**路径参数**

| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| id | Long | 是 | 应用ID |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "微信",
    "icon": "/images/apps/wechat.svg",
    "description": "微信是一款跨平台的通讯工具，支持单人、多人参与。",
    "category": "社交通讯",
    "developer": "腾讯",
    "systemRequirements": "Windows 7及以上，内存2GB以上",
    "screenshots": "/images/screenshots/screenshot-1.svg,/images/screenshots/screenshot-2.svg",
    "downloads": 15000000,
    "createTime": "2024-01-01T00:00:00",
    "updateTime": "2024-12-01T10:30:00",
    "latestVersion": "3.9.8",
    "quickLinks": [
      {
        "id": 1,
        "appId": 1,
        "title": "官方网站",
        "url": "https://weixin.qq.com",
        "linkType": "website"
      }
    ],
    "versions": [
      {
        "id": 1,
        "appId": 1,
        "versionNumber": "3.9.8",
        "releaseDate": "2024-12-01",
        "fileSize": "180MB",
        "md5": "a1b2c3d4e5f6...",
        "changelog": "1. 优化性能\n2. 修复已知问题",
        "filePath": "/downloads/wechat-3.9.8.zip",
        "createTime": "2024-12-01T10:30:00"
      }
    ]
  }
}
```

**cURL示例**

```bash
curl -X GET "http://localhost:8080/api/apps/1"
```

---

### 4.3 获取分类列表

获取所有应用分类。

**请求**

```
GET /api/apps/categories
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    "社交通讯",
    "办公效率",
    "开发工具",
    "影音娱乐",
    "设计创作"
  ]
}
```

---

## 5. 版本管理接口

### 5.1 获取版本列表

获取指定应用的版本列表，支持版本号和日期筛选。

**请求**

```
GET /api/apps/{appId}/versions
```

**路径参数**

| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| appId | Long | 是 | 应用ID |

**请求参数**

| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| versionNumber | String | 否 | 版本号筛选（模糊匹配） |
| startDate | Date | 否 | 发布日期起始（格式：yyyy-MM-dd） |
| endDate | Date | 否 | 发布日期结束（格式：yyyy-MM-dd） |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "appId": 1,
      "versionNumber": "3.9.8",
      "releaseDate": "2024-12-01",
      "fileSize": "180MB",
      "md5": "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6",
      "changelog": "1. 优化性能\n2. 修复已知问题",
      "filePath": "/downloads/wechat-3.9.8.zip",
      "createTime": "2024-12-01T10:30:00"
    }
  ]
}
```

---

## 6. 下载服务接口

### 6.1 下载文件

下载指定版本的应用文件，支持断点续传。**需要登录认证**。

**请求**

```
GET /api/download/{versionId}
```

**路径参数**

| 参数 | 类型 | 必填 | 描述 |
|------|------|------|------|
| versionId | Long | 是 | 版本ID |

**认证方式**

```bash
# 方式一：请求头
Authorization: Bearer <token>

# 方式二：查询参数
GET /api/download/1?token=<token>
```

**请求头**

| 头部 | 必填 | 描述 |
|------|------|------|
| Range | 否 | 断点续传范围，格式：bytes=start-end |

**响应**

- 成功时返回文件流（动态生成的ZIP文件，包含README.txt和changelog.txt）
- Content-Type: `application/octet-stream`
- Content-Disposition: `attachment; filename="app-version.zip"`

**响应头**

| 头部 | 描述 |
|------|------|
| Accept-Ranges | bytes（表示支持断点续传） |
| Content-Length | 文件大小（字节） |
| Content-Range | 断点续传时返回，格式：bytes start-end/total |

**状态码**

| 状态码 | 描述 |
|--------|------|
| 200 | 完整下载 |
| 206 | 部分内容（断点续传） |
| 401 | 未登录或令牌无效 |
| 404 | 版本不存在 |
| 416 | 请求范围无效 |

**cURL示例**

```bash
# 普通下载（使用token参数）
curl -X GET "http://localhost:8080/api/download/1?token=<your_jwt_token>" -o app.zip

# 普通下载（使用Authorization头）
curl -X GET "http://localhost:8080/api/download/1" \
  -H "Authorization: Bearer <your_jwt_token>" -o app.zip

# 断点续传（从第1000字节开始）
curl -X GET "http://localhost:8080/api/download/1?token=<token>" \
  -H "Range: bytes=1000-" -o app.zip
```

---

### 6.2 获取下载信息

获取版本的下载相关信息。

**请求**

```
GET /api/download/{versionId}/info
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "appId": 1,
    "versionNumber": "3.9.8",
    "releaseDate": "2024-12-01",
    "fileSize": "180MB",
    "md5": "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6",
    "changelog": "1. 优化性能\n2. 修复已知问题",
    "filePath": "/downloads/wechat-3.9.8.zip",
    "createTime": "2024-12-01T10:30:00"
  }
}
```

---

### 6.3 获取下载历史

获取当前用户的下载历史记录。**需要登录认证**。

**请求**

```
GET /api/download/history
```

**请求参数**

| 参数 | 类型 | 必填 | 默认值 | 描述 |
|------|------|------|--------|------|
| page | Integer | 否 | 1 | 页码 |
| size | Integer | 否 | 20 | 每页数量 |

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "versionId": 1,
      "userId": 1,
      "ipAddress": "192.168.1.100",
      "downloadTime": "2024-12-15T14:30:00",
      "appName": "微信",
      "appIcon": "/images/apps/wechat.svg",
      "versionNumber": "3.9.8",
      "fileSize": "180MB"
    }
  ]
}
```

**cURL示例**

```bash
curl -X GET "http://localhost:8080/api/download/history" \
  -H "Authorization: Bearer <your_jwt_token>"
```

---

## 7. 数据模型

### 7.1 User（用户）

| 字段 | 类型 | 描述 |
|------|------|------|
| id | Long | 用户ID |
| username | String | 用户名 |
| password | String | 密码（MD5+盐值加密） |
| email | String | 邮箱 |
| createTime | DateTime | 创建时间 |
| updateTime | DateTime | 更新时间 |

### 7.2 App（应用）

| 字段 | 类型 | 描述 |
|------|------|------|
| id | Long | 应用ID |
| name | String | 应用名称 |
| icon | String | 图标路径（如 /images/apps/wechat.svg） |
| description | String | 应用描述 |
| category | String | 分类 |
| developer | String | 开发者 |
| systemRequirements | String | 系统要求 |
| screenshots | String | 截图路径（逗号分隔） |
| downloads | Integer | 下载次数 |
| createTime | DateTime | 创建时间 |
| updateTime | DateTime | 更新时间 |

### 7.3 Version（版本）

| 字段 | 类型 | 描述 |
|------|------|------|
| id | Long | 版本ID |
| appId | Long | 所属应用ID |
| versionNumber | String | 版本号 |
| releaseDate | Date | 发布日期 |
| fileSize | String | 文件大小 |
| md5 | String | 文件MD5校验值 |
| changelog | String | 更新日志 |
| filePath | String | 文件路径 |
| createTime | DateTime | 创建时间 |

### 7.4 DownloadRecord（下载记录）

| 字段 | 类型 | 描述 |
|------|------|------|
| id | Long | 记录ID |
| versionId | Long | 版本ID |
| userId | Long | 用户ID |
| ipAddress | String | 下载者IP |
| downloadTime | DateTime | 下载时间 |

---

## 8. 错误码说明

### 8.1 HTTP状态码

| 状态码 | 描述 |
|--------|------|
| 200 | 请求成功 |
| 206 | 部分内容（断点续传） |
| 400 | 请求参数错误 |
| 401 | 未认证或认证失败 |
| 404 | 资源不存在 |
| 416 | 请求范围无效 |
| 429 | 请求过于频繁（限流） |
| 500 | 服务器内部错误 |

### 8.2 业务错误码

| 错误码 | 描述 |
|--------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 认证失败 |
| 404 | 数据不存在 |
| 429 | 请求过于频繁 |
| 500 | 服务器错误 |

### 8.3 错误响应示例

```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

```json
{
  "code": 429,
  "message": "请求过于频繁，请稍后再试",
  "data": null
}
```

---

## 附录

### A. 测试账号

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | 123456 | 管理员账号 |
| test | 123456 | 测试账号 |

### B. 限流规则

| 接口类型 | 限制 | 说明 |
|----------|------|------|
| 普通接口 | 60次/分钟 | 基于IP地址 |
| 下载接口 | 10次/分钟 | 基于IP地址 |

### C. 前端API调用示例

```javascript
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器 - 添加认证头
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 用户登录
export function login(username, password) {
  return api.post('/user/login', { username, password })
}

// 用户注册
export function register(username, password, email) {
  return api.post('/user/register', { username, password, email })
}

// 获取应用列表
export function getAppList(params) {
  return api.get('/apps', { params })
}

// 获取应用详情
export function getAppDetail(id) {
  return api.get(`/apps/${id}`)
}

// 获取下载历史
export function getDownloadHistory(page, size) {
  return api.get('/download/history', { params: { page, size } })
}

// 下载文件URL（带token）
export function getDownloadUrl(versionId) {
  const token = localStorage.getItem('token')
  return `/api/download/${versionId}?token=${token}`
}
```

---

**文档版本**: v1.1.0  
**最后更新**: 2026-02-09
