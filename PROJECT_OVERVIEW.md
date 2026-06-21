# NeoMall 项目资料

## 1. 项目简介

NeoMall 是一个前后端分离的全栈电商系统，包含用户前台商城、运营管理后台、Spring Boot 后端 API 服务和 Docker 基础设施。项目支持商品浏览、用户认证、购物车、结算下单、模拟支付、待支付订单取消、库存锁定/释放/扣减、后台商品管理、分类管理、订单管理、用户管理和运营看板等核心电商流程。

当前代码仍保留部分历史命名，例如 Java 包名 `com.minimall.api`、数据库名 `mini_mall`、Docker 容器名 `mini-mall-*`、本地存储 key `mini_mall_*`。这些不影响项目运行，但如果要对外展示或正式部署，后续可以进一步统一为 NeoMall。

## 2. 项目模块结构

```text
neomall/
  mall-web/                  # 用户前台商城，Next.js App Router
  mall-admin/                # 运营管理后台，Vue 3 + Element Plus
  mall-api/                  # Spring Boot 后端 API
  deploy/                    # Docker Compose、MySQL 初始化脚本、Nginx 配置
  README.md                  # 项目基础说明
  PROJECT_OVERVIEW.md        # 项目结构和功能资料
  DEVELOPMENT_REVIEW.md      # 开发复盘和经验总结
```

主要模块说明：

- `mall-web`：面向普通用户，负责首页、商品列表、商品详情、购物车、结算、订单、登录注册等页面。
- `mall-admin`：面向运营管理员，负责 Dashboard、商品、分类、订单、用户等后台管理页面。
- `mall-api`：提供认证、商品、分类、购物车、订单、支付、库存、后台管理等 REST API。
- `deploy`：提供 MySQL、Redis、Elasticsearch、RabbitMQ、MinIO、Nginx 的本地 Docker 基础设施。
- 根目录：包含项目文档、源码压缩包、项目树文件和 Git 配置。

## 3. 技术栈说明

### 用户前台 mall-web

- Next.js 16，使用 App Router。
- React 19。
- TypeScript。
- SWR，用于前端数据请求和缓存刷新。
- 原生 `fetch` 封装在 `mall-web/lib/api.ts`。
- Tailwind CSS 4，页面样式主要通过 className 编写。
- `lucide-react`，用于前台图标。
- `next/image`，用于商品图片渲染。

### 管理后台 mall-admin

- Vue 3。
- Vite 6。
- TypeScript。
- Vue Router，路由见 `mall-admin/src/router.ts`。
- Element Plus，表格、表单、弹窗、分页等后台组件。
- Axios，封装在 `mall-admin/src/api.ts`。
- `lucide-vue-next`，用于后台侧边栏和 Dashboard 图标。
- ECharts 依赖已安装，但当前 Dashboard 使用 CSS 进度条和卡片展示，没有深度使用 ECharts。
- Pinia 依赖已安装，但当前主要通过本地状态和 localStorage 管理登录状态，未形成复杂 store。

### 后端 mall-api

- Java 17。
- Spring Boot 3.3.5。
- Spring Web，提供 REST Controller。
- Spring Security，后台 `/api/admin/**` 要求 ADMIN 角色。
- JWT，自定义 `JwtService` 生成和校验 HMAC-SHA256 token。
- Spring Data JPA，数据库访问层使用 Repository。
- Bean Validation，DTO 上使用 `@NotBlank`、`@NotNull`、`@Min` 等约束。
- MySQL，生产/默认配置连接 `mini_mall`。
- H2，本地 `local` profile 使用文件数据库 `../.data/mini-mall`。
- Redis Starter 已接入配置，但当前业务使用较轻，代码中尚未形成明显缓存闭环。
- RabbitMQ AMQP Starter 已接入，`EventPublisher` 会发布商品搜索同步消息；本地 MQ 离线时会捕获异常，不阻塞主流程。
- Elasticsearch 通过 `SearchIndexService` 使用 `RestClient` 写入商品索引；搜索结果仍以 MySQL 为主，ES 目前偏轻量同步。
- Springdoc OpenAPI 已接入，Swagger UI 路径为 `/swagger-ui.html`。
- MinIO 在 Docker 基础设施中存在，但后端当前没有 MinIO Java SDK 上传逻辑，商品图片主要使用静态 URL。

### 基础设施 deploy

- Docker Compose。
- MySQL 8.4，端口 `3306`，初始化脚本 `deploy/mysql/init.sql`。
- Redis 7.4，端口 `6379`。
- Elasticsearch 8.15.3，端口 `9200`，关闭 xpack security。
- RabbitMQ 3.13 Management，端口 `5672` 和管理台 `15672`。
- MinIO，端口 `9000`，控制台 `9001`。
- Nginx，端口 `8080`，当前主要代理 `/api/` 到宿主机后端 `8088`。

## 4. 业务功能清单

### 用户前台 mall-web

- 首页：登录态检查、分类入口、Hero 展示、精选商品。
- 商品列表：分类筛选、排序、关键词参数透传。
- 商品详情：SKU 选择、库存展示、购买数量选择器、加入购物车、去结算。
- 登录/注册：登录后保存 token，注册后自动登录。
- 购物车：查看购物车、勾选商品、修改数量、删除购物车项、合计金额。
- 结算下单：填写收货信息，按已选购物车项创建订单。
- 我的订单：订单列表、状态中文展示、模拟支付、取消待支付订单。
- 退出登录：清除 localStorage 中的 token 和用户信息。

### 管理后台 mall-admin

- 运营工作台 Dashboard：8 个 KPI 卡片、最近订单、订单状态分布、低库存商品、快捷操作。
- 商品管理：商品列表、新增、编辑、删除、分类筛选、状态筛选、关键词/商品 ID 搜索、分页、库存展示。
- 分类管理：分类列表、新建、编辑、删除、排序字段维护。
- 订单管理：查看订单、查看商品明细、修改订单状态。
- 用户管理：用户列表、新增人员/管理员、邮箱/昵称搜索、角色筛选、状态筛选、启用/禁用账号。
- 权限保护：后台路由通过 token 判断是否登录，后端 `/api/admin/**` 通过 ADMIN 角色保护。

### 后端 mall-api

- 认证授权：注册、登录、JWT 签发、JWT 过滤器、当前用户解析。
- 用户与角色：CUSTOMER/ADMIN 角色，后台新增人员，后台启用/禁用账号。
- 商品与分类：前台查询、后台增删改查、状态管理。
- 购物车：加入购物车、更新数量/选中状态、删除购物车项。
- 订单：创建订单、查询订单详情、查询我的订单、模拟支付、取消待支付订单、后台订单管理。
- 库存：下单锁定库存、支付扣减真实库存并释放锁定库存、取消订单释放锁定库存、库存日志记录。
- 搜索与消息：商品创建/更新时写 Elasticsearch 索引并尝试发布 RabbitMQ 同步事件。

## 5. 核心业务流程

### 用户登录流程

```text
前端登录页
-> POST /api/auth/login
-> AuthController.login
-> AuthService 通过 AuthenticationManager 校验邮箱和密码
-> JwtService 返回 JWT
-> 前端保存 token 到 localStorage
-> 后续请求携带 Authorization: Bearer <token>
```

### 商品浏览流程

```text
首页 / 商品列表 / 商品详情
-> mall-web/lib/api.ts 调用 /api/products 或 /api/products/{id}
-> CatalogController
-> ProductService 查询 ProductRepository
-> CatalogMapper 组装分类、SKU、价格、库存字段
-> 前端渲染商品卡片或详情页
```

### 加入购物车流程

```text
商品详情页选择 SKU 和数量
-> POST /api/cart/items
-> CartController.add
-> CurrentUserService 校验登录用户
-> CartService 校验 SKU 与 availableStock
-> 新建或累加 cart_items
-> 返回 CartResponse
```

### 下单流程

```text
购物车选择商品
-> 结算页提交收货信息
-> POST /api/orders
-> OrderService.create
-> 校验选中购物车项和 SKU 可售库存
-> 创建 CustomerOrder 和 OrderItem
-> SKU lockedStock += quantity
-> 写入 InventoryLog(reason=ORDER_LOCK)
-> 删除已结算购物车项
-> 返回订单
```

### 支付流程

```text
我的订单页点击模拟支付
-> POST /api/orders/{id}/pay
-> OrderService.simulatePay
-> 校验订单属于当前用户且状态为 PENDING_PAYMENT
-> SKU lockedStock -= quantity
-> SKU stock -= quantity
-> 写入 Payment 和 InventoryLog(reason=ORDER_PAID)
-> 订单状态改为 PAID
```

### 取消订单流程

```text
待支付订单点击取消订单
-> POST /api/orders/{id}/cancel
-> OrderService.cancel
-> 校验订单属于当前用户
-> 只有 PENDING_PAYMENT 可取消，已 CANCELLED 幂等返回
-> SKU lockedStock -= quantity
-> 写入 InventoryLog(reason=ORDER_CANCELLED)
-> 订单状态改为 CANCELLED
-> 保留订单和订单项历史
```

### 后台管理流程

```text
管理员登录后台
-> POST /api/auth/login
-> 前端校验 roles 包含 ADMIN
-> 后续请求访问 /api/admin/**
-> SecurityConfig 要求 hasRole("ADMIN")
-> 后台页面调用商品、分类、订单、用户管理接口
```

## 6. 代码结构说明

### mall-web

- `app/page.tsx`：前台首页，检查登录态，展示分类入口、Hero 和精选商品。
- `app/products/page.tsx`：商品列表页，使用 URL 参数实现分类和排序筛选。
- `app/products/[id]/page.tsx`：商品详情页，展示 SKU、库存、价格，支持数量选择和加入购物车。
- `app/cart/page.tsx`：购物车页，支持选中、数量修改、删除、合计金额。
- `app/checkout/page.tsx`：结算页，提交收货信息并创建订单。
- `app/orders/page.tsx`：我的订单页，展示订单列表，支持模拟支付和取消待支付订单。
- `app/login/page.tsx`：前台登录页，默认填入测试用户账号。
- `app/register/page.tsx`：前台注册页，注册成功后保存登录态。
- `components/Header.tsx`：前台顶部导航栏，包含搜索、购物车、我的订单、登录/退出。
- `components/PageShell.tsx`：前台页面统一外壳，包含 Header 和主内容宽度。
- `components/ProductCard.tsx`：商品卡片组件。
- `lib/api.ts`：前台 fetch API 封装、token 存储、金额格式化、ApiError。
- `lib/types.ts`：前台 Category、Product、Cart、Order、Auth 等类型定义。
- `lib/i18n.ts`：分类、商品、SKU、订单状态中文展示映射。

### mall-admin

- `src/main.ts`：创建 Vue 应用，注册 Element Plus、路由和全局样式。
- `src/App.vue`：后台整体布局，左侧深色导航栏、顶部 header、退出登录。
- `src/router.ts`：后台路由定义和登录守卫。
- `src/api.ts`：后台 Axios API 封装、管理员 token 存储、金额格式化。
- `src/types.ts`：后台商品、分类、订单、用户、请求 DTO 类型。
- `src/views/LoginView.vue`：后台登录页，登录后校验 ADMIN 角色。
- `src/views/DashboardView.vue`：运营工作台，前端汇总商品/订单/用户数据生成看板。
- `src/views/ProductManageView.vue`：商品管理页，含筛选、分页、新建、编辑、删除、库存展示。
- `src/views/CategoryManageView.vue`：分类管理页，含新建、编辑、删除。
- `src/views/OrderManageView.vue`：订单管理页，展示订单明细并允许修改状态。
- `src/views/UserManageView.vue`：用户管理页，含新增人员、筛选、启用/禁用账号。
- `src/i18n.ts`：后台中文显示映射。
- `src/styles.css`：后台全局样式。

### mall-api

- `controller`：REST 入口。
  - `AuthController`：注册、登录。
  - `CatalogController`：前台商品和分类查询。
  - `CartController`：购物车查询、加入、更新、删除。
  - `OrderController`：用户下单、订单列表/详情、模拟支付、取消订单。
  - `AdminController`：后台商品、分类、订单、用户管理。
- `service`：业务逻辑。
  - `AuthService`：注册、登录、密码加密、JWT 返回。
  - `ProductService`：商品查询、后台增删改查、状态管理、索引同步。
  - `CategoryService`：分类管理。
  - `CartService`：购物车数量和库存校验。
  - `OrderService`：下单、支付、取消、库存锁定/释放/扣减。
  - `UserAdminService`：后台用户列表、新增、启用/禁用保护规则。
  - `CurrentUserService`：从 Authentication 获取当前用户。
  - `SearchIndexService`：写入 Elasticsearch 商品索引。
  - `EventPublisher`：发布 RabbitMQ 商品同步事件。
  - `CatalogMapper`：商品/分类实体转 DTO。
- `repository`：JPA Repository。
  - `ProductRepository`、`ProductSkuRepository`、`CategoryRepository`、`CartItemRepository`、`OrderRepository`、`PaymentRepository`、`InventoryLogRepository`、`UserRepository`、`RoleRepository`。
- `domain`：数据库实体。
  - `Product`、`ProductSku`、`ProductImage`、`Category`、`CartItem`、`CustomerOrder`、`OrderItem`、`Payment`、`InventoryLog`、`AppUser`、`Role`。
  - 枚举：`ProductStatus`、`OrderStatus`、`UserStatus`。
- `dto`：请求和响应结构。
  - `AuthDtos`、`CatalogDtos`、`CartDtos`、`OrderDtos`、`UserDtos`。
- `security`：安全相关。
  - `JwtService`、`JwtAuthenticationFilter`、`MallUserDetailsService`。
- `config`：配置类。
  - `SecurityConfig`、`AsyncMessagingConfig`、`LocalSeedDataInitializer`、`DefaultAccountInitializer`。
- `common`：通用异常处理。
  - `ApiException`、`GlobalExceptionHandler`。

## 7. 修改索引表

| 想修改的功能 | 主要修改位置 |
| --- | --- |
| 修改前台顶部导航栏 | `mall-web/components/Header.tsx` |
| 修改首页 | `mall-web/app/page.tsx` |
| 修改商品列表页 | `mall-web/app/products/page.tsx` |
| 修改商品详情页 | `mall-web/app/products/[id]/page.tsx` |
| 修改购物车页面 | `mall-web/app/cart/page.tsx` |
| 修改结算页面 | `mall-web/app/checkout/page.tsx` |
| 修改我的订单页面 | `mall-web/app/orders/page.tsx` |
| 修改前台登录/注册 | `mall-web/app/login/page.tsx`、`mall-web/app/register/page.tsx` |
| 修改前台 API 调用 | `mall-web/lib/api.ts`、`mall-web/lib/types.ts` |
| 修改后台整体布局 | `mall-admin/src/App.vue`、`mall-admin/src/styles.css` |
| 修改后台路由 | `mall-admin/src/router.ts` |
| 修改后台工作台 | `mall-admin/src/views/DashboardView.vue` |
| 修改后台商品管理 | `mall-admin/src/views/ProductManageView.vue` |
| 修改后台分类管理 | `mall-admin/src/views/CategoryManageView.vue` |
| 修改后台订单管理 | `mall-admin/src/views/OrderManageView.vue` |
| 修改后台用户管理 | `mall-admin/src/views/UserManageView.vue` |
| 修改后台 API 调用 | `mall-admin/src/api.ts`、`mall-admin/src/types.ts` |
| 修改商品接口 | `CatalogController`、`AdminController`、`ProductService`、`ProductRepository`、`CatalogDtos` |
| 修改分类接口 | `CatalogController`、`AdminController`、`CategoryService`、`CategoryRepository` |
| 修改购物车逻辑 | `CartController`、`CartService`、`CartItemRepository`、`CartDtos` |
| 修改订单逻辑 | `OrderController`、`OrderService`、`OrderRepository`、`OrderDtos` |
| 修改库存逻辑 | `OrderService`、`ProductSku`、`InventoryLog`、`InventoryLogRepository` |
| 修改支付逻辑 | `OrderService`、`Payment`、`PaymentRepository` |
| 修改权限/JWT | `SecurityConfig`、`JwtService`、`JwtAuthenticationFilter`、`MallUserDetailsService`、`CurrentUserService` |
| 修改后台用户规则 | `UserAdminService`、`UserRepository`、`UserDtos`、`AdminController` |
| 修改数据库初始化数据 | `deploy/mysql/init.sql`、`LocalSeedDataInitializer.java` |
| 修改 Docker 服务 | `deploy/docker-compose.yml` |
| 修改 Nginx 代理 | `deploy/nginx/default.conf` |

## 8. 本地启动方式

### 1. 启动 Docker 基础设施

```bash
docker compose -f deploy/docker-compose.yml up -d
```

常用检查：

```bash
docker compose -f deploy/docker-compose.yml ps
```

### 2. 启动后端

默认连接 Docker MySQL：

```bash
cd mall-api
mvn spring-boot:run
```

如果使用本地 H2 profile：

```bash
cd mall-api
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

也可以先打包再运行：

```bash
cd mall-api
mvn package
java -jar target/mall-api-0.1.0.jar --spring.profiles.active=local
```

### 3. 启动前台商城

```bash
cd mall-web
npm install
npm run dev
```

### 4. 启动管理后台

```bash
cd mall-admin
npm install
npm run dev
```

### 常用访问地址

- 用户前台：`http://localhost:3000`
- 管理后台：`http://localhost:5173`
- 后端 API：`http://localhost:8088`
- Swagger UI：`http://localhost:8088/swagger-ui.html`
- Nginx 基础入口：`http://localhost:8080`
- Elasticsearch：`http://localhost:9200`
- RabbitMQ 管理台：`http://localhost:15672`，账号 `mall`，密码 `mall123`
- MinIO 控制台：`http://localhost:9001`，账号 `mall`，密码 `mall12345`
- H2 Console：`http://localhost:8088/h2-console`，仅 `local` profile 启用

## 9. 测试账号

真实初始化数据仍使用历史 Mini Mall 邮箱：

- 普通用户：`customer@minimall.dev` / `password123`
- 管理员：`admin@minimall.dev` / `admin123`

账号来源：

- `deploy/mysql/init.sql` 初始化 MySQL。
- `LocalSeedDataInitializer.java` 在 `local` profile 下初始化 H2 数据。
- `DefaultAccountInitializer.java` 会同步默认账号密码。

后续如果要对外展示，可以把默认账号迁移到 `@neomall.dev`，但需要同时修改初始化脚本、后端种子数据、前后台登录页默认值和文档。

## 10. 后续可扩展方向

- 接入真实支付渠道，替换当前模拟支付。
- 增加用户地址管理，结算页从地址簿选择收货地址。
- 增加订单超时自动取消，释放长期锁定库存。
- 商品图片上传到 MinIO，并在后台商品表单中管理图片。
- 将前台商品搜索真正接入 Elasticsearch，而不仅是商品变更时写入索引。
- 使用 Redis 缓存首页商品、分类和热门商品。
- 使用 RabbitMQ 异步处理订单事件、搜索索引同步、库存预警。
- 增加商品评价、收藏、优惠券、售后等电商能力。
- 增加操作日志，记录后台商品、订单、用户操作。
- 细化 RBAC 权限，不同后台角色拥有不同菜单和操作权限。
- 增加单元测试、集成测试和 Playwright 端到端测试。
- 增加 CI/CD 和正式部署脚本。
- 深度统一 NeoMall 命名，包括 Java 包名、数据库名、Docker 容器名、配置前缀等。
