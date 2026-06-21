# NeoMall 开发复盘

## 1. 项目开发过程概述

NeoMall 是从 Mini Mall 课程 Demo 逐步演进出来的完整电商展示项目。项目最初具备前台商城、后端 API 和 Docker 基础设施的雏形，随后逐步统一页面品牌为 NeoMall，并把“静态商城页面”推进为“可运行的全链路电商项目”。

目前代码已经覆盖三条主线：

- 用户前台商城：登录/注册、首页、商品浏览、商品详情、购物车、结算下单、我的订单、模拟支付、取消待支付订单。
- 运营管理后台：Dashboard、商品管理、分类管理、订单管理、用户管理、人员新增、账号启用/禁用。
- 后端业务服务：认证授权、商品分类、购物车、订单、支付、库存、后台管理、搜索索引同步、消息事件发布。

开发过程不是一次性重写，而是围绕真实问题持续迭代：

- 将 Mini Mall 的页面展示名称逐步改成 NeoMall。
- 优化前台首页、分类区域、商品详情页、订单页等用户体验。
- 增加商品数据和本地商品图片，减少外链图片加载失败。
- 优化后台商品管理的筛选、分页、库存、商品 ID 搜索和表格布局。
- 将后台 Dashboard 从简单统计卡片升级为运营看板。
- 增加用户管理的新增人员、角色筛选、状态筛选和启用/禁用保护规则。
- 补齐取消待支付订单并释放锁定库存的业务闭环。

代码层面仍有历史痕迹，例如 `com.minimall.api` 包名、`mini_mall` 数据库名、`mini-mall-*` Docker 容器名等。它们说明项目是增量演进而来，而不是完全从零重命名。

## 2. AI 辅助开发的经验

这个项目的经验是：不能直接让 AI 一次性开发完整电商系统。电商项目涉及页面、接口、权限、订单、库存、数据库和部署，一次性生成很容易遗漏业务闭环，或者出现“页面好看但不能用”的情况。

更有效的方式是：

- 先明确产品形态和页面目标，例如“课程 Demo”还是“完整项目展示”。
- 再按业务闭环逐个推进，例如登录闭环、购物车闭环、下单闭环、库存闭环。
- 每次只给 AI 一个明确问题、修改范围和验收标准。
- 要求 AI 先审查真实代码，再做最小必要修改。
- 每次修改后运行构建或测试命令。

Codex 更适合做：

- 阅读项目目录和代码。
- 修改具体文件。
- 补前后端接口。
- 跑 `npm run build`、`mvn test`、`git status`。
- 根据报错继续修复。

GPT 更适合做：

- 业务逻辑分析。
- 页面信息架构设计。
- 提示词整理。
- 复盘总结。
- 帮助判断一个功能是否符合真实产品预期。

用户在过程中仍然非常关键：

- 发现页面丑、交互不顺、文案不合适。
- 通过截图指出具体区域。
- 判断后台字段是否符合真实运营习惯。
- 决定是否修改后端、是否保留历史数据、是否需要 Docker。
- 对最终产品形态进行取舍。

## 3. 推荐的开发流程

### 1. 产品想法阶段

明确项目是什么、给谁看、要展示哪些能力。不要一开始就写接口和数据库，先确定业务范围和展示目标。

### 2. 页面 UI 原型阶段

先做主要页面结构：前台首页、商品列表、详情页、购物车、订单页、后台 Dashboard、商品管理、用户管理。这个阶段可以使用假数据，但要把主要交互入口摆出来。

### 3. 假数据阶段

使用 mock 数据验证页面密度、字段名称、空状态、按钮位置、卡片布局。不要急着接数据库，否则会把 UI 问题和接口问题混在一起。

### 4. 模拟跳转阶段

让页面之间先能跳转，例如商品详情到购物车、购物车到结算、结算到订单。即使还没有真实接口，也要先确认用户路径合理。

### 5. API 和数据结构定义阶段

定义前端类型、后端 DTO、数据库实体和接口路径。要特别确认金额单位、库存字段、订单状态、用户角色等核心字段。

### 6. 后端开发阶段

实现 Controller、Service、Repository 和数据库表。这个阶段要把核心业务约束放在后端，例如库存不能超卖、订单只能本人取消、后台接口必须 ADMIN。

### 7. 前端接真实接口阶段

把 mock 数据替换成 `mall-web/lib/api.ts`、`mall-admin/src/api.ts` 中的真实请求。注意处理登录态、401、业务错误和空状态。

### 8. 业务闭环验证阶段

逐个验证登录、商品浏览、加入购物车、下单、支付、取消订单、后台管理。不要只看页面是否显示，还要看数据库是否变化正确。

### 9. 页面体验优化阶段

在业务闭环跑通后，再优化视觉、文案、布局、表格、筛选、分页、确认弹窗和移动端适配。

### 10. 文档整理和部署阶段

最后补齐 README、项目资料、开发复盘、启动方式、测试账号、部署说明和后续优化清单。

## 4. 纵向业务闭环开发方法

电商项目不适合只按页面横向开发。只按页面做，容易出现“页面有按钮，但按钮背后的接口、数据、库存和权限都没打通”。更可靠的方式是按纵向闭环推进。

### 登录闭环

- 页面：`mall-web/app/login/page.tsx`、`mall-admin/src/views/LoginView.vue`
- 前端 API：`mall-web/lib/api.ts`、`mall-admin/src/api.ts`
- 后端 Controller：`AuthController`
- Service：`AuthService`
- Repository：`UserRepository`
- 数据库变化：无新增时只读取用户；注册会写入 `users` 和 `user_roles`
- 页面反馈：登录成功跳转，失败显示错误
- 验证方式：使用默认账号登录，检查 localStorage token 和后续接口 Authorization

### 商品浏览闭环

- 页面：`mall-web/app/page.tsx`、`mall-web/app/products/page.tsx`、`mall-web/app/products/[id]/page.tsx`
- 前端 API：`api.products()`、`api.product(id)`
- 后端 Controller：`CatalogController`
- Service：`ProductService`、`CatalogMapper`
- Repository：`ProductRepository`
- 数据库变化：无，查询 `products`、`categories`、`product_skus`
- 页面反馈：商品卡片、SKU、价格、库存、分类显示
- 验证方式：分类筛选、排序、详情页库存与数据库一致

### 加入购物车闭环

- 页面：`mall-web/app/products/[id]/page.tsx`
- 前端 API：`api.addCart(skuId, quantity)`
- 后端 Controller：`CartController`
- Service：`CartService`
- Repository：`CartItemRepository`、`ProductSkuRepository`
- 数据库变化：新增或更新 `cart_items`
- 页面反馈：加入成功提示，未登录跳转登录，库存不足显示错误
- 验证方式：选择数量后加入购物车，检查购物车数量是否一致

### 购物车修改闭环

- 页面：`mall-web/app/cart/page.tsx`
- 前端 API：`api.updateCart()`、`api.deleteCart()`
- 后端 Controller：`CartController`
- Service：`CartService`
- Repository：`CartItemRepository`
- 数据库变化：更新 `quantity`、`selected` 或删除购物车项
- 页面反馈：数量、勾选状态和合计金额刷新
- 验证方式：加减数量、取消勾选、删除商品

### 下单闭环

- 页面：`mall-web/app/checkout/page.tsx`
- 前端 API：`api.createOrder()`
- 后端 Controller：`OrderController`
- Service：`OrderService.create`
- Repository：`OrderRepository`、`CartItemRepository`、`InventoryLogRepository`
- 数据库变化：写入 `orders`、`order_items`、`inventory_logs`，更新 `product_skus.locked_stock`，删除已结算购物车项
- 页面反馈：创建成功后跳转我的订单
- 验证方式：检查订单状态为 `PENDING_PAYMENT`，SKU 可售库存减少

### 支付闭环

- 页面：`mall-web/app/orders/page.tsx`
- 前端 API：`api.pay(id)`
- 后端 Controller：`OrderController`
- Service：`OrderService.simulatePay`
- Repository：`PaymentRepository`、`ProductSkuRepository`、`InventoryLogRepository`
- 数据库变化：写入 `payments`，订单状态改为 `PAID`，`stock` 减少，`locked_stock` 释放
- 页面反馈：订单状态变为已支付，不再显示支付按钮
- 验证方式：检查 `payments`、`orders`、`product_skus`、`inventory_logs`

### 取消订单闭环

- 页面：`mall-web/app/orders/page.tsx`
- 前端 API：`api.cancelOrder(id)`
- 后端 Controller：`OrderController`
- Service：`OrderService.cancel`
- Repository：`OrderRepository`、`ProductSkuRepository`、`InventoryLogRepository`
- 数据库变化：订单状态改为 `CANCELLED`，`locked_stock` 释放，写入 `ORDER_CANCELLED` 库存日志
- 页面反馈：订单状态变为已取消，不再显示模拟支付和取消按钮
- 验证方式：创建待支付订单后取消，确认可售库存恢复

### 后台商品管理闭环

- 页面：`mall-admin/src/views/ProductManageView.vue`
- 前端 API：`mall-admin/src/api.ts`
- 后端 Controller：`AdminController`
- Service：`ProductService`
- Repository：`ProductRepository`、`CategoryRepository`
- 数据库变化：增删改 `products`、`product_skus`、`product_images`
- 页面反馈：列表刷新、筛选生效、库存展示正确
- 验证方式：新增/编辑/删除商品，运行后台构建

### 后台用户管理闭环

- 页面：`mall-admin/src/views/UserManageView.vue`
- 前端 API：`api.users()`、`api.createUser()`、`api.updateUserStatus()`
- 后端 Controller：`AdminController`
- Service：`UserAdminService`
- Repository：`UserRepository`、`RoleRepository`
- 数据库变化：写入 `users`、`user_roles`，更新用户状态
- 页面反馈：新增成功、筛选生效、启用/禁用按钮状态正确
- 验证方式：新增客户/管理员，尝试禁用当前管理员和默认管理员

## 5. 本项目遇到的重要问题和修复记录

### 项目命名问题

- 初始项目名是 Mini Mall，作为课程 Demo 不够正式。
- 页面展示和文案逐步统一为 NeoMall。
- 当前仍有历史技术命名：Java 包名、数据库名、Docker 容器名、本地 token key。
- 这些可作为后续统一命名任务，不建议在业务功能迭代中顺手大改。

### 商品管理问题

- 数据库 ID 不连续是正常现象，不应要求数据库主键连续。
- 后台表格更适合展示“序号 + 商品ID”，序号用于阅读，商品ID用于定位数据。
- 商品 ID 搜索不能用 `includes` 模糊匹配，数字输入应精确匹配数据库 ID。
- 库存不能在前端默认写成 0，要由后端 DTO 返回 `totalStock` 和 `availableStock`。
- 库存展示应是 `可售库存 / 总库存`，例如 `99 / 100`。
- 删除商品需要二次确认；真实电商更推荐下架而不是硬删除，避免影响历史订单。

### 库存逻辑问题

- `stock` 表示总库存或实际剩余库存基数。
- `lockedStock` 表示已被待支付订单占用但尚未支付扣减的库存。
- `availableStock = stock - lockedStock`。
- 下单时只增加 `lockedStock`，防止超卖。
- 支付时减少 `stock` 并减少 `lockedStock`。
- 取消待支付订单时减少 `lockedStock`，释放可售库存。
- 库存展示和库存判断都应以后端为准，不能只靠前端猜测。

### 订单问题

- 待支付订单需要取消订单按钮，否则用户提交错误订单后无法处理。
- 取消订单不是删除订单，订单历史和订单项必须保留。
- 取消订单必须释放锁定库存，否则商品会被永久占用。
- 已支付、已发货、已完成订单不能由用户取消。
- 订单创建时间如果为空或 0，前端不能显示 1970，应显示 `-` 或真实时间。
- 前端订单状态需要转换为中文：待支付、已支付、已取消、已发货、已完成。

### 用户管理问题

- 客户账号不建议硬删除，因为订单、购物车、支付记录可能关联用户。
- 管理员账号可以禁用/启用，但必须保护当前登录管理员。
- 系统必须至少保留一个可用管理员。
- 默认管理员需要保护，当前代码保护 `admin@neomall.dev`，同时兼容历史账号 `admin@minimall.dev`。
- 后台新增人员必须使用 BCrypt 加密密码，不能明文保存。
- 创建时间为空或异常时，前端应显示 `-`，不能显示 1970。
- Codex 验证时应避免创建乱码测试用户；如果必须验证新增功能，应使用可识别的测试邮箱并及时说明。

### Dashboard 工作台问题

- 后台工作台不能只是裸文字列表或少量空卡片。
- 当前 Dashboard 已使用 8 个 KPI 卡片、最近订单、订单状态分布、低库存商品、快捷操作。
- 数据主要由前端调用 `api.products()`、`api.orders()`、`api.users()` 后汇总。
- 图标统一使用 `lucide-vue-next`，整体保持蓝黑 + 橙色强调色。
- UI 优化提示词不能只说“优化页面”，要明确模块、布局、字段、状态和视觉风格。

### 分页和 Element Plus 问题

- Element Plus 分页 page-size 下拉可能受父容器 `overflow`、`z-index`、`teleported`、Popper 定位影响。
- 不能用写死 `top/left` 的方式修复，否则换页数或滚动位置后会错位。
- 更稳妥的方式是排查父容器布局，必要时改成独立 `el-select` 控制 pageSize。

### 前台商品详情问题

- 加入购物车前应允许用户选择数量，而不是固定加入 1 件。
- 数量不能小于 1，也不能超过当前 SKU 可售库存。
- 切换 SKU 时，数量要自动校正到新 SKU 库存范围内。
- 未登录、库存不足、网络错误不能全部当成未登录处理；前端需要保留 HTTP 状态码。

## 6. 提示词经验总结

给 Codex 的提示词应尽量像一个小型需求文档，而不是一句“帮我优化”。推荐原则：

- 先审查，不要直接改。
- 一次只修一个闭环。
- 明确问题现象。
- 明确期望结果。
- 明确排查范围和重点文件。
- 明确不要修改哪些地方。
- 明确验证命令。
- 要求输出修改报告。
- 要求运行 build/test。
- 不要让 AI 大范围重构。

通用 Codex 提示词模板：

```text
请先审查当前项目代码，再做最小必要修改。

目标：
1. [说明业务目标]
2. [说明页面或接口目标]

重点检查：
- [前端页面路径]
- [前端 API/types 路径]
- [后端 Controller/Service/DTO/Repository 路径]

当前问题：
1. [具体现象]
2. [具体现象]

修改要求：
1. [明确功能规则]
2. [明确边界条件]
3. [明确错误处理]
4. [明确不要破坏的已有功能]

不要修改：
1. [例如不要改金额单位]
2. [例如不要改登录逻辑]
3. [例如不要大范围重构]

验证要求：
- cd [前端目录] && npm run build
- 如果改后端：cd mall-api && mvn test

最终输出：
1. 修改了哪些文件
2. 核心逻辑如何实现
3. 构建和测试结果
4. 是否还有遗留问题
```

## 7. 调试和验证方法

### 前端调试

- 浏览器手动测试页面流程。
- F12 Console 查看 React/Vue 报错。
- F12 Network 查看请求 URL、状态码、请求体和响应体。
- 检查 localStorage 中的 token 和用户信息。
- 使用 `npm run build` 发现类型和构建错误。

### 后端调试

- 查看 Spring Boot 控制台日志。
- 用 Swagger UI 或 curl/Invoke-RestMethod 测试接口。
- 检查 `401`、`403`、`400`、`404` 是否符合业务预期。
- 使用 `mvn test` 验证后端编译和测试。
- 使用 `docker compose ps` 检查基础设施是否运行。

### 数据库验证 SQL

```sql
select id, email, nickname, status from users;
select u.id, u.email, r.code
from users u
join user_roles ur on u.id = ur.user_id
join roles r on r.id = ur.role_id
order by u.id;

select id, name, status from products;
select id, sku_name, stock, locked_stock from product_skus;

select id, order_no, status, total_cents, created_at
from orders
order by id desc;

select * from order_items order by id desc;
select * from payments order by id desc;
select * from inventory_logs order by id desc;
```

### 典型验证场景

- 登录普通用户后访问首页、商品列表、商品详情。
- 未登录点击加入购物车，应跳转登录页。
- 商品详情选择数量加入购物车，购物车数量应一致。
- 购物车修改数量，合计金额应变化。
- 提交订单后，SKU `locked_stock` 应增加。
- 模拟支付后，订单状态变为 `PAID`，`stock` 和 `locked_stock` 应变化。
- 取消待支付订单后，订单状态变为 `CANCELLED`，`locked_stock` 应释放。
- 管理员登录后台后访问 `/api/admin/**` 成功，普通用户访问应被拒绝。
- 禁用默认管理员或当前登录管理员应被拒绝。

## 8. 下一次开发类似项目的推荐路线

1. 先让 GPT 做产品和业务逻辑分析，明确项目边界和核心闭环。
2. 再让 Codex 做静态 UI 原型，先确认页面信息架构。
3. 使用 mock 数据跑通页面展示。
4. 模拟页面跳转，确认用户路径。
5. 定义 API、DTO、数据库表和状态枚举。
6. 做后端基础功能和权限控制。
7. 前端逐步替换真实 API。
8. 每个闭环验证后 commit。
9. 最后统一美化、文案、异常处理和文档。
10. 部署前再统一命名、环境变量、数据库迁移和安全配置。

这条路线能减少返工：先确认“产品是否对”，再确认“流程是否通”，最后确认“工程是否稳”。

## 9. Git 提交和项目管理建议

- 每完成一个业务闭环就 commit，例如“商品详情数量选择器”“订单取消并释放库存”。
- 不要堆大量 AI 修改后再提交，否则回滚和审查都会困难。
- 每次修改前运行 `git status`，确认哪些文件已经脏了。
- 对重要里程碑打 tag，例如 `v0.1-neomall-mvp`。
- AI 改坏时，优先回滚当前小提交或当前文件，不要整仓库硬重置。
- README、PROJECT_OVERVIEW、DEVELOPMENT_REVIEW 应随功能变化更新。
- 提交信息建议描述业务闭环，而不是只写“update files”。
- 文档、前台、后台、后端尽量分开提交，便于 review。

## 10. 后续优化清单

- 完成正式部署方案，区分 dev/local/prod 配置。
- 完善 README，加入更清晰的启动、账号、截图和演示流程。
- 深度统一 NeoMall 命名，包括包名、数据库、容器、配置 key。
- 商品图片上传到 MinIO，后台支持上传和预览。
- 增加用户地址管理。
- 增加订单超时自动取消任务。
- 增加后台操作日志。
- 增加自动化测试，覆盖 CartService、OrderService、UserAdminService。
- 增加 Playwright 端到端测试，覆盖登录、下单、支付、取消。
- 增加 CI/CD，自动运行前后端构建和测试。
- 优化移动端适配，特别是后台表格和前台购物车。
- 增加项目展示页或演示脚本，方便答辩、面试或作品集展示。
