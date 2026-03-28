# 应用商店系统设计文档

## 1. 系统架构

### 1.1 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                        客户端 (浏览器)                        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     Nginx (端口 8081)                        │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ 静态资源    │  │ /api/* 代理 │  │ /images/* 代理      │  │
│  │ Vue SPA     │  │ → :8080     │  │ → :8080             │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                Spring Boot 后端 (端口 8080)                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                    拦截器层                           │   │
│  │  RateLimitInterceptor (IP限流)                       │   │
│  │  AuthInterceptor (JWT认证)                           │   │
│  └──────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                   Controller 层                       │   │
│  │  AppController | UserController | DownloadController │   │
│  └──────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                    Service 层                         │   │
│  │  AppService | UserService | DownloadService          │   │
│  └──────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                    Mapper 层                          │   │
│  │  MyBatis-Plus 数据访问                                │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    MySQL 8.0 (端口 3306)                     │
└─────────────────────────────────────────────────────────────┘
```

### 1.2 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 前端框架 | Vue.js | 3.x |
| 状态管理 | Pinia | 2.x |
| 路由 | Vue Router | 4.x |
| UI组件 | Element Plus | 2.x |
| 构建工具 | Vite | 5.x |
| 后端框架 | Spring Boot | 3.x |
| ORM | MyBatis-Plus | 3.x |
| 数据库 | MySQL | 8.0 |
| 反向代理（生产可选） | Nginx | - |

---

## 2. 数据库设计

### 2.1 ER图

```
┌─────────────┐       ┌─────────────┐       ┌─────────────────┐
│    USER     │       │     APP     │       │   QUICK_LINK    │
├─────────────┤       ├─────────────┤       ├─────────────────┤
│ id          │       │ id          │◄──────│ app_id          │
│ username    │       │ name        │       │ link_type       │
│ password    │       │ icon        │       │ title           │
│ email       │       │ description │       │ url             │
│ nickname    │       │ category    │       │ icon            │
│ status      │       │ developer   │       │ sort_order      │
│ create_time │       │ downloads   │       └─────────────────┘
│ update_time │       │ create_time │
└─────────────┘       │ update_time │
       │              └─────────────┘
       │                     │
       │                     ▼
       │              ┌─────────────┐
       │              │   VERSION   │
       │              ├─────────────┤
       │              │ id          │
       │              │ app_id      │
       │              │ version_num │
       │              │ release_date│
       │              │ file_size   │
       │              │ md5         │
       │              │ changelog   │
       │              │ file_path   │
       │              └─────────────┘
       │                     │
       ▼                     ▼
┌─────────────────────────────────┐
│       DOWNLOAD_RECORD           │
├─────────────────────────────────┤
│ id                              │
│ version_id                      │
│ user_id                         │
│ ip_address                      │
│ status (0-失败, 1-成功)         │
│ download_time                   │
└─────────────────────────────────┘
```

### 2.2 表结构

#### user 用户表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名(唯一) |
| password | VARCHAR(100) | 密码(MD5+盐) |
| email | VARCHAR(100) | 邮箱 |
| nickname | VARCHAR(50) | 昵称 |
| status | TINYINT | 状态: 0-禁用, 1-正常 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### app 应用表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 应用名称 |
| icon | VARCHAR(255) | 图标路径 |
| description | TEXT | 应用描述 |
| category | VARCHAR(50) | 分类 |
| developer | VARCHAR(100) | 开发者 |
| system_requirements | TEXT | 系统要求 |
| screenshots | TEXT | 截图列表(JSON) |
| downloads | INT | 下载次数 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

#### version 版本表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| app_id | BIGINT | 应用ID(外键) |
| version_number | VARCHAR(50) | 版本号 |
| release_date | DATE | 发布日期 |
| file_size | VARCHAR(20) | 文件大小 |
| md5 | VARCHAR(32) | MD5校验值 |
| changelog | TEXT | 更新日志 |
| file_path | VARCHAR(255) | 文件路径 |
| create_time | DATETIME | 创建时间 |

#### download_record 下载记录表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| version_id | BIGINT | 版本ID(外键) |
| user_id | BIGINT | 用户ID |
| ip_address | VARCHAR(50) | IP地址 |
| status | TINYINT | 状态: 0-失败, 1-成功 |
| download_time | DATETIME | 下载时间 |

---

## 3. 接口设计

### 3.1 用户接口

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| POST | `/api/user/login` | 用户登录 | 否 |
| POST | `/api/user/register` | 用户注册 | 否 |

### 3.2 应用接口

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/apps` | 获取应用列表 | 否 |
| GET | `/api/apps/{id}` | 获取应用详情 | 否 |
| GET | `/api/apps/categories` | 获取分类列表 | 否 |

### 3.3 版本接口

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/versions/{appId}` | 获取版本列表 | 否 |

### 3.4 下载接口

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/download/{versionId}` | 下载文件 | 是 |
| GET | `/api/download/{versionId}/info` | 获取下载信息 | 是 |
| GET | `/api/download/history` | 获取下载历史 | 是 |

### 3.5 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

---

## 4. 安全设计

### 4.1 认证机制

- **JWT Token**: 登录成功后返回token，有效期24小时
- **Token传递**: 支持 `Authorization: Bearer {token}` 头部或 `?token={token}` 参数
- **密码加密**: MD5 + 盐值 (`password + "appstore_salt"`)

### 4.2 限流机制

| 接口类型 | 限制 | 时间窗口 |
|----------|------|----------|
| 普通API | 60次 | 1分钟 |
| 下载API | 10次 | 1分钟 |

### 4.3 接口权限

| 接口 | 权限要求 |
|------|----------|
| `/api/user/login` | 公开 |
| `/api/user/register` | 公开 |
| `/api/apps/**` | 公开 |
| `/api/versions/**` | 公开 |
| `/api/download/**` | 需要登录 |

---

## 5. 前端设计

### 5.1 页面结构

| 页面 | 路由 | 描述 |
|------|------|------|
| 应用列表 | `/` | 首页，展示应用卡片列表 |
| 应用详情 | `/app/:id` | 应用详细信息、版本列表 |
| 下载历史 | `/history` | 用户下载记录 |

### 5.2 组件设计

| 组件 | 功能 |
|------|------|
| AppCard | 应用卡片展示 |
| SearchBar | 搜索栏 |
| FilterPanel | 筛选面板 |
| VersionSelector | 版本选择器 |
| DownloadProgress | 下载进度面板 |
| LoginDialog | 登录/注册弹窗 |
| LazyImage | 图片懒加载 |
| QuickLinks | 快捷链接 |

### 5.3 状态管理

| Store | 职责 |
|-------|------|
| app | 应用列表、详情、筛选状态 |
| user | 用户登录状态、token管理 |
| download | 下载任务、进度管理 |

---

## 6. UI/UX规范

### 6.1 色彩系统

| 用途 | 色值 |
|------|------|
| 主色 | `#6366f1` |
| 主色-深 | `#4f46e5` |
| 成功色 | `#10b981` |
| 警告色 | `#f59e0b` |
| 危险色 | `#ef4444` |
| 文字-主要 | `#1e293b` |
| 文字-次要 | `#64748b` |
| 背景-页面 | `#f8fafc` |
| 背景-卡片 | `#ffffff` |

### 6.2 响应式断点

| 断点 | 宽度 | 布局 |
|------|------|------|
| 移动端 | <640px | 单列 |
| 小屏 | 640-767px | 2列 |
| 中屏 | 768-1023px | 3列 |
| 大屏 | ≥1024px | 4列 |

### 6.3 动画规范

| 场景 | 时长 | 缓动 |
|------|------|------|
| 按钮悬停 | 0.15s | ease |
| 卡片悬停 | 0.25s | ease |
| 页面切换 | 0.35s | ease |

---

## 7. 部署架构

### 7.1 运行方式

- **开发**：Vite 开发服务器（默认 5173），通过开发代理将 `/api`、`/images` 转发到 Spring Boot（8080）。
- **生产**：执行 `npm run build` 生成 `dist`，由 Nginx 托管静态文件，并将 `/api`、`/images`、`/downloads` 反向代理到本机 Spring Boot（8080）。示例配置见项目内 `frontend-user/nginx.conf`（需将 `root` 指向构建产物目录，或把 `dist` 内容部署到该目录）。

### 7.2 Nginx 路由约定

- `/` → Vue SPA 静态文件（`try_files` 支持前端路由）
- `/api/*` → 代理到后端 8080
- `/images/*`、`/downloads/*` → 代理到后端静态与下载资源
