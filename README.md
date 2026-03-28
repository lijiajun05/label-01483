# App Store H5

响应式H5应用商店，支持移动端和PC端全面兼容，包含用户认证、应用下载、下载历史等完整功能。

## 快速开始

### Docker Compose 一键启动（推荐）

```bash
# 一键构建并启动所有服务
docker-compose up --build
```

访问：
- 前端：http://localhost:8081
- 后端 API：http://localhost:8080/api

### 传统本地开发方式

1. 安装并启动 MySQL 8.0，创建数据库并导入 `mysql/init/init.sql`。
2. 在 `backend` 中按 `src/main/resources/application.yml` 配置数据源后执行 `mvn spring-boot:run`。
3. 在 `frontend-user` 中执行 `npm install` 与 `npm run dev`。

访问：前端 http://localhost:5173 ，后端 API http://localhost:8080/api 。

更详细的说明见 [本地开发](#本地开发) 和 [Docker部署](#Docker部署)。

## 测试账号

| 用户名 | 密码 | 说明 |
|--------|------|------|
| admin | 123456 | 管理员账号 |
| test | 123456 | 测试账号 |

## 题目内容

设计一个功能完整、视觉统一的响应式H5应用列表页面，需实现移动端和PC端的全面兼容，确保在不同屏幕尺寸（从320px宽度的移动设备到1920px以上的桌面显示器）下均能提供一致且优质的用户体验。该页面开发需包含前端界面实现与后端接口开发两部分，具体要求如下： 

### 功能需求 
1. **APP列表展示功能**： 
- 以卡片式布局展示APP列表，每个卡片需包含APP名称、图标、简介、最新版本号、发布日期等基础信息 
- 支持列表分页加载或无限滚动加载机制 
- 实现列表搜索、分类筛选功能（按类别、更新时间、下载量等维度） 

2. **APP详情查看功能**： 
- 点击列表项可展开或跳转至详情视图，展示完整介绍内容 
- 详情页需包含详细功能描述、截图展示区、系统要求、开发者信息等 
- 实现完整版本更新记录展示，按时间倒序排列，每条记录需包含版本号、更新日期、更新内容摘要及完整更新日志查看入口 

3. **版本选择与下载功能**： 
- 在详情页提供历史版本选择器，支持按版本号/发布日期筛选 
- 每个版本项需显示版本号、发布日期、文件大小、MD5校验值等信息 
- 实现下载按钮功能，点击后触发文件下载流程，包含下载进度显示 
- 支持下载历史记录查看功能 

4. **快速访问链接功能**： 
- 在APP卡片及详情页提供固定区域展示相关快速访问链接 
- 链接类型包括：官方网站、帮助文档、开发者社区、反馈渠道等 
- 支持链接分类与图标化展示 

### 技术要求 
1. **前端开发**： 
- 采用响应式设计，使用Flexbox/Grid布局系统，结合媒体查询实现多端适配 
- 实现流畅的交互动画（包括列表项悬停效果、详情展开/收起过渡、加载状态动画等） 
- 确保页面加载性能优化，首屏加载时间≤3秒，图片资源需实现懒加载 
- 兼容主流现代浏览器（Chrome 80+、Safari 13+、Firefox 75+、Edge 80+）及主流移动设备浏览器 

2. **后端开发**： 
- 设计并实现RESTful API接口，包含APP列表查询、详情获取、版本列表、下载链接生成等功能 
- 实现数据存储方案，设计合理的数据库表结构存储APP信息、版本数据等 
- 开发文件存储与下载服务，支持断点续传功能 
- 实现必要的权限控制与接口安全机制 

### 交付标准 
- 完整的前端源代码（包含HTML/CSS/JS文件或对应框架源代码） 
- 完整的后端源代码（包含接口实现、数据模型、服务逻辑等） 
- 数据库设计文档与API接口文档 
- 测试报告（包含功能测试、兼容性测试、性能测试结果） 
- 部署说明文档 

页面设计应遵循现代UI/UX设计原则，确保视觉吸引力与易用性的平衡，同时保证代码的可维护性与扩展性。

## 技术栈

- **前端**：Vue 3 + Vite + Element Plus + Pinia + Axios + SCSS
- **后端**：Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8.0

## 功能特性

### 核心功能

- ✅ **用户系统** - 注册、登录、JWT认证
- ✅ **应用列表** - 卡片式布局，支持分页加载
- ✅ **搜索筛选** - 关键词搜索、分类筛选、多维度排序
- ✅ **应用详情** - 完整介绍、截图展示、系统要求、开发者信息
- ✅ **版本管理** - 历史版本列表、版本筛选、更新日志
- ✅ **文件下载** - 下载进度显示、断点续传支持
- ✅ **下载历史** - 查看个人下载记录
- ✅ **快捷链接** - 官网、文档、社区、反馈等快速入口

### 安全特性

- ✅ **JWT认证** - 下载接口需要登录
- ✅ **IP限流** - 普通接口60次/分钟，下载接口10次/分钟
- ✅ **Token验证** - 下载链接支持token参数

### 前端特性

- ✅ **响应式设计** - 移动端/PC端全面适配 (320px ~ 1920px+)
- ✅ **图片懒加载** - 优化首屏加载性能
- ✅ **交互动画** - 悬停效果、过渡动画、加载状态
- ✅ **本地资源** - 图标、截图使用本地SVG资源

## 项目结构

```
app-store-h5/
├── backend/                    # 后端服务 (Spring Boot)
│   ├── src/main/java/com/appstore/
│   │   ├── controller/         # 控制器
│   │   │   ├── AppController.java
│   │   │   ├── DownloadController.java
│   │   │   ├── UserController.java
│   │   │   └── VersionController.java
│   │   ├── service/            # 服务层
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── dto/                # 数据传输对象
│   │   ├── interceptor/        # 拦截器
│   │   │   ├── AuthInterceptor.java      # JWT认证
│   │   │   └── RateLimitInterceptor.java # IP限流
│   │   ├── config/             # 配置类
│   │   ├── exception/          # 异常处理
│   │   └── util/               # 工具类
│   └── src/main/resources/
│       ├── application.yml
│       └── static/images/      # 静态图片资源
│           ├── apps/           # 应用图标 (SVG)
│           ├── screenshots/    # 应用截图 (SVG)
│           ├── default-icon.svg
│           └── default-screenshot.svg
│
├── frontend-user/              # 前端用户端 (Vue 3)
│   └── src/
│       ├── api/                # API请求
│       ├── components/         # 公共组件
│       │   ├── AppCard.vue
│       │   ├── DownloadProgress.vue
│       │   ├── FilterPanel.vue
│       │   ├── LazyImage.vue
│       │   ├── LoginDialog.vue
│       │   ├── QuickLinks.vue
│       │   ├── SearchBar.vue
│       │   ├── VersionSelector.vue
│       │   └── icons/
│       ├── stores/             # Pinia状态管理
│       │   ├── app.js
│       │   ├── download.js
│       │   └── user.js
│       └── views/              # 页面视图
│           ├── AppList.vue
│           ├── AppDetail.vue
│           └── DownloadHistory.vue
│
├── mysql/init/init.sql         # 数据库初始化
├── docs/                       # 文档
│   ├── api_documentation.md
│   ├── project_design.md
│   └── test_report.md
```

## API接口

### 公开接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/apps` | GET | 获取应用列表(分页、搜索、筛选) |
| `/api/apps/{id}` | GET | 获取应用详情 |
| `/api/apps/categories` | GET | 获取所有分类 |
| `/api/versions/{appId}` | GET | 获取版本列表 |
| `/api/user/login` | POST | 用户登录 |
| `/api/user/register` | POST | 用户注册 |

### 需要认证的接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/download/{versionId}` | GET | 下载文件(支持断点续传) |
| `/api/download/{versionId}/info` | GET | 获取下载信息 |
| `/api/download/history` | GET | 获取下载历史 |

## 本地开发

### 环境要求

- Node.js 18+
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### 前端开发

```bash
cd frontend-user
npm install
npm run dev
```

访问 http://localhost:5173

### 后端开发

```bash
cd backend
mvn spring-boot:run
```

API地址 http://localhost:8080

### 生产环境（Nginx）

1. 构建前端：`cd frontend-user && npm install && npm run build`。
2. 将 `dist` 目录内容部署到 Nginx 的站点根目录（与 `frontend-user/nginx.conf` 中 `root` 一致，可按需修改路径）。
3. 将 `nginx.conf` 纳入 Nginx 配置（如 `include` 到 `conf.d/`），确保本机已启动 MySQL 与后端（默认监听 8080）。上游地址在配置中默认为 `127.0.0.1:8080`；若后端仅在 Docker 中以服务名 `backend` 暴露，可把 `upstream appstore_backend` 改为 `server backend:8080` 等。

## Docker部署

### 项目结构更新

项目现已支持 Docker Compose 一键部署，新增文件如下：

```
app-store-h5/
├── backend/
│   └── Dockerfile              # 后端服务 Dockerfile
├── frontend-user/
│   └── Dockerfile              # 前端服务 Dockerfile
└── docker-compose.yml          # Docker Compose 配置文件
```

### Docker 操作命令

```bash
# 构建并启动所有服务
docker-compose up --build

# 后台运行
docker-compose up -d --build

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 停止服务并清除数据卷（慎用！）
docker-compose down -v

# 单独重启某个服务
docker-compose restart backend
docker-compose restart frontend
```

### 服务说明

- **MySQL 服务**: 数据库服务，端口 3306，数据持久化存储在 `mysql-data` 数据卷中
- **Backend 服务**: Spring Boot 后端服务，端口 8080
- **Frontend 服务**: Vue 3 前端服务（Nginx），端口 8081

### 配置说明

- 数据库初始化脚本 `mysql/init/init.sql` 会在第一次启动时自动执行
- 后端配置通过环境变量注入，自动连接到 MySQL 服务
- 前端 Nginx 配置已优化，支持 API 代理和静态资源缓存

## 相关文档

- [API接口文档](docs/api_documentation.md)
- [项目设计文档](docs/project_design.md)
- [测试报告](docs/test_report.md)
