# Mini Mall 项目说明文档

## 1. 项目整体描述

Mini Mall 是一个微型电商商城项目，目标是实现一个接近真实互联网电商系统的基础版本。项目采用前后端分离架构，包含前台商城、管理后台、后端 API 服务和 Docker 基础设施。

当前项目已经完成基础电商闭环：用户可以浏览商品、查看商品详情、注册登录、加入购物车、提交订单并完成模拟支付；后端可以连接 Docker 中的 MySQL、Redis、RabbitMQ、Elasticsearch、MinIO 等基础服务；订单和库存数据会真实写入 MySQL。

这个项目目前可以理解为一个可运行的 MVP 版本：基础功能和主干架构已经打通，后续可以继续扩展搜索、缓存、异步消息、图片上传、后台权限、自动化测试和生产部署等更完整的工程能力。

## 2. 技术栈

### 前台商城 mall-web

- Next.js 16
- React 19
- TypeScript
- TailwindCSS 4
- SWR
- next/image
- lucide-react

前台商城负责普通用户使用的页面，包括首页、商品列表、商品详情、购物车、登录注册和订单页面。

### 管理后台 mall-admin

- Vue 3
- Vite 6
- TypeScript
- Pinia
- Vue Router
- Element Plus
- Axios
- ECharts
- lucide-vue-next

管理后台负责管理员使用的页面，包括商品管理、分类管理、订单管理、用户管理和数据面板等后台能力。

### 后端服务 mall-api

- Spring Boot 3.3
- Java 17
- Spring Web
- Spring Security
- JWT
- Spring Data JPA
- Bean Validation
- MySQL Connector
- Redis Starter
- RabbitMQ AMQP Starter
- Springdoc OpenAPI
- H2 local profile

后端服务负责认证、商品、分类、购物车、订单、支付、库存和后台管理接口。

### 基础设施 deploy

- Docker Compose
- MySQL 8.4
- Redis 7.4
- Elasticsearch 8.15
- RabbitMQ 3.13 Management
- MinIO
- Nginx

基础设施用于本地开发环境，一键启动数据库、缓存、搜索、消息队列、对象存储和反向代理。

## 3. 项目目录结构

```txt
Mini Mall/
  mall-web/                 # Next.js 前台商城
    app/                    # App Router 页面
    components/             # 前台复用组件
    lib/                    # API 请求、类型定义、工具函数
    next.config.ts          # Next.js 配置
    package.json            # 前台依赖和脚本

  mall-admin/               # Vue 3 管理后台
    src/                    # 后台源码
    vite.config.ts          # Vite 配置
    package.json            # 后台依赖和脚本

  mall-api/                 # Spring Boot 后端服务
    src/main/java/          # Java 源码
    src/main/resources/     # Spring 配置
    pom.xml                 # Maven 依赖

  deploy/                   # Docker 和部署配置
    docker-compose.yml      # 基础设施编排
    mysql/init.sql          # MySQL 初始化表和测试数据
    nginx/default.conf      # Nginx 配置

  .data/                    # 本地 H2 数据目录，仅 local profile 使用
  .tools/                   # 本地 Maven 等开发工具
  README.md                 # 简要说明
  PROJECT_OVERVIEW.md       # 当前项目说明文档
```

## 4. 整体架构设计

项目采用前后端分离架构。前台商城和管理后台都是独立前端应用，它们通过 HTTP API 调用 Spring Boot 后端。后端统一访问 MySQL、Redis、Elasticsearch、RabbitMQ 和 MinIO。

```txt
普通用户
  -> mall-web
  -> mall-api
  -> MySQL / Redis / Elasticsearch / RabbitMQ / MinIO

管理员
  -> mall-admin
  -> mall-api
  -> MySQL / Redis / Elasticsearch / RabbitMQ / MinIO
```

当前后端采用单体模块化架构，而不是微服务。这样更适合学习和本地开发：目录清晰、部署简单、调试成本低，同时保留了后续拆分服务的空间。

## 5. 已完成的基础能力

当前已经完成并验证的基础能力包括：

- 前台商城可以访问
- 管理后台可以访问
- 后端 Spring Boot 服务可以运行
- Docker 基础设施可以启动
- MySQL 数据库可以连接并真实落库
- Redis 服务可用
- Elasticsearch 服务可用
- RabbitMQ 管理台可用
- MinIO 服务可用
- 用户注册、登录和 JWT 鉴权
- 商品列表、商品详情、分类筛选
- 购物车添加、查看和结算
- 创建订单
- 模拟支付
- 支付后库存扣减
- 订单项保存商品快照

## 6. 尚未完成和可扩展功能

下面这些不是基础运行必须项，而是后续让项目更接近真实电商系统的进阶能力。

### 搜索增强

- 商品写入或更新后同步到 Elasticsearch
- 商品搜索真正从 Elasticsearch 查询
- 支持关键词高亮、价格区间、分类聚合、销量排序

### 缓存增强

- Redis 缓存首页商品、分类列表、热点商品
- 登录 token 黑名单
- 热点商品库存缓存
- 缓存更新和失效策略

### 消息队列增强

- 商品变更后通过 RabbitMQ 异步同步搜索索引
- 订单创建后发送订单事件
- 支付成功后发送库存扣减事件
- 订单超时自动取消并释放库存

### 图片和文件管理

- 接入 MinIO 上传商品图片
- 后台商品编辑时支持图片上传、排序、删除
- 商品图片不再依赖外部图片 URL

### 管理后台增强

- 更完整的商品 CRUD
- 分类排序和层级分类
- 订单发货、取消、完成状态流转
- 用户禁用和角色管理
- 操作日志
- 数据看板图表

### 工程质量增强

- 后端单元测试和集成测试
- 前端组件测试
- API 自动化测试
- GitHub Actions 或 Jenkins CI/CD
- Docker Compose 一键启动前后端应用
- 生产环境 Nginx 配置
- 日志、监控和异常追踪

## 7. 前台商城模块设计

前台商城位于 `mall-web/`，使用 Next.js App Router。

### 页面职责

- 首页：展示分类入口、活动区域、热门商品
- 商品列表：支持分类筛选、搜索参数、排序
- 商品详情：展示商品信息、SKU、价格、库存和加入购物车入口
- 登录注册：普通用户账号注册和登录
- 购物车：展示购物车商品、数量和结算入口
- 订单页：展示用户订单和订单状态

### 设计思路

前台商城主要面向普通消费者，所以页面强调浏览效率和购买路径。商品卡片使用较高密度布局，接近电商平台的信息流体验。

前台通过 `lib/api.ts` 封装后端请求，通过 SWR 获取数据并在页面中渲染。登录后将 JWT 保存到前端状态或本地存储中，后续请求携带 token 调用受保护接口。

### 图片说明

商品数据中已经包含图片 URL。当前外部图片来源是 Unsplash。由于本地网络代理可能导致 Next.js 图片优化失败，项目已在 `next.config.ts` 中启用 `images.unoptimized = true`，让浏览器直接加载图片。

后续更推荐将商品图片上传到 MinIO，再由后端返回稳定的本地对象存储地址。

## 8. 管理后台模块设计

管理后台位于 `mall-admin/`，使用 Vue 3 + Vite + Element Plus。

### 页面职责

- 管理员登录
- 数据面板
- 商品管理
- 分类管理
- 订单管理
- 用户管理

### 设计思路

后台面向运营或管理员，重点不是视觉营销，而是高效完成管理动作。页面使用 Element Plus 作为基础 UI，适合表格、表单、弹窗、分页、筛选和状态管理。

后台请求通过 Axios 调用后端 Admin API。管理员登录后使用 JWT 访问 `/api/admin/**` 相关接口，后端通过角色判断是否具有管理员权限。

## 9. 后端模块设计

后端位于 `mall-api/`，使用 Spring Boot。

### 分层结构

后端整体采用经典分层设计：

```txt
controller   # 接收 HTTP 请求，处理参数和权限入口
service      # 编写业务逻辑
repository   # 访问数据库
domain       # JPA 实体和业务枚举
dto          # 请求和响应对象
security     # JWT、认证和权限配置
config       # 跨域、初始化、配置类
common       # 通用异常和响应处理
```

### 核心职责

- 认证服务：注册、登录、JWT 签发、用户身份识别
- 商品服务：商品查询、商品详情、后台商品管理
- 分类服务：分类查询和后台分类管理
- 购物车服务：添加购物车、修改数量、删除、查询
- 订单服务：创建订单、订单列表、订单详情、模拟支付
- 库存服务：下单锁定库存、支付扣减库存、取消释放库存
- 管理服务：后台商品、分类、订单和用户管理接口

### 环境配置

后端有两种运行方式：

- 默认配置：连接 Docker 中的 MySQL、Redis、RabbitMQ、Elasticsearch
- local profile：使用 H2 本地数据库，适合 Docker 不可用时快速演示

当前项目已切回默认配置，后端连接 Docker 中的 MySQL 和 Redis。

## 10. 数据库设计

核心表由 `deploy/mysql/init.sql` 初始化。

### 用户和权限

- `users`：用户账号、密码、昵称、状态
- `roles`：角色，例如 `CUSTOMER`、`ADMIN`
- `user_roles`：用户和角色关系

### 商品和分类

- `categories`：商品分类
- `products`：商品基础信息
- `product_images`：商品图片
- `product_skus`：商品规格、价格、库存、锁定库存

### 购物车和订单

- `cart_items`：购物车项
- `orders`：订单主表
- `order_items`：订单商品快照
- `payments`：模拟支付记录
- `inventory_logs`：库存变更日志

### 关键设计原则

- 金额使用整数分存储，例如 29900 表示 299.00 元
- 订单项保存商品名称、图片、SKU、价格等快照
- 下单时锁定库存
- 支付成功后扣减真实库存并释放锁定库存
- 库存变更写入日志，方便追踪

## 11. 核心业务流程

### 商品浏览

```txt
用户打开前台页面
  -> mall-web 请求 /api/products
  -> mall-api 查询 MySQL
  -> 返回商品列表
  -> 前台渲染商品卡片
```

### 登录认证

```txt
用户提交邮箱和密码
  -> mall-api 校验用户和密码
  -> 生成 JWT
  -> 前端保存 token
  -> 后续请求携带 Authorization: Bearer token
```

### 加入购物车

```txt
用户选择 SKU 加入购物车
  -> 后端校验商品和库存
  -> 写入 cart_items
  -> 返回购物车数据
```

### 下单和支付

```txt
用户提交订单
  -> 后端读取已选购物车项
  -> 校验商品状态和可用库存
  -> 创建订单和订单项
  -> 锁定库存 locked_stock + quantity
  -> 删除已结算购物车项
  -> 订单状态为 PENDING_PAYMENT

用户模拟支付
  -> 后端校验订单状态
  -> 创建 payment 记录
  -> 订单状态改为 PAID
  -> stock - quantity
  -> locked_stock - quantity
  -> 写入库存日志
```

## 12. API 设计概览

### 前台 API

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/products`
- `GET /api/products/{id}`
- `GET /api/categories`
- `GET /api/cart`
- `POST /api/cart/items`
- `PUT /api/cart/items/{id}`
- `DELETE /api/cart/items/{id}`
- `POST /api/orders`
- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/orders/{id}/pay`

### 后台 API

- `GET /api/admin/products`
- `POST /api/admin/products`
- `PUT /api/admin/products/{id}`
- `DELETE /api/admin/products/{id}`
- `PUT /api/admin/products/{id}/status`
- `GET /api/admin/categories`
- `POST /api/admin/categories`
- `PUT /api/admin/categories/{id}`
- `DELETE /api/admin/categories/{id}`
- `GET /api/admin/orders`
- `GET /api/admin/orders/{id}`
- `PUT /api/admin/orders/{id}/status`
- `GET /api/admin/users`

## 13. 本地启动方式

### 启动 Docker 基础设施

```powershell
docker compose -f deploy/docker-compose.yml up -d
```

### 启动后端

```powershell
cd mall-api
java -jar target/mall-api-0.1.0.jar
```

默认后端地址：

```txt
http://localhost:8088
```

### 启动前台商城

```powershell
cd mall-web
npm run dev
```

前台地址：

```txt
http://localhost:3000
```

### 启动管理后台

```powershell
cd mall-admin
npm run dev
```

后台地址：

```txt
http://localhost:5173
```

## 14. 测试账号

普通用户：

```txt
customer@minimall.dev
password123
```

管理员：

```txt
admin@minimall.dev
admin123
```

## 15. 当前项目定位

Mini Mall 当前已经完成基础电商项目的地基和主干。它适合用于课程项目、作品集项目、全栈开发练习和电商架构学习。

项目现在不是生产级完整商城，但已经具备继续扩展的基础。后续只需要围绕搜索、缓存、消息队列、图片上传、后台管理、测试和部署继续增强，就可以逐步演进成更完整的互联网风格电商系统。
