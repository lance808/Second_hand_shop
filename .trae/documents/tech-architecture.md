# 技术架构文档

## 1. 架构总览

```
┌──────────────────────────────────────────────────┐
│                    Browser                        │
│  ┌─────────────────────────────────────────────┐ │
│  │         Static HTML / CSS / JS               │ │
│  │  (index login register detail publish edit   │ │
│  │   cart orders profile)                       │ │
│  └──────────────────┬──────────────────────────┘ │
│                     │ fetch() + Authorization     │
│          localStorage (JWT Token)                 │
└─────────────────────┼────────────────────────────┘
                      │
┌─────────────────────┼────────────────────────────┐
│             Spring Boot (port 8080)               │
│  ┌──────────────────┴──────────────────────────┐ │
│  │          Interceptor (LoginInterceptor)       │ │
│  │          JWT 校验：拦截 /api/**               │ │
│  │          排除：register/login/category/**     │ │
│  │                /product/list /product/*       │ │
│  │                /comment/product/**            │ │
│  └──────────────────┬──────────────────────────┘ │
│  ┌──────────────────┴──────────────────────────┐ │
│  │               REST Controllers (9)            │ │
│  └──────────────────┬──────────────────────────┘ │
│  ┌──────────────────┴──────────────────────────┐ │
│  │              Service Layer (7)                │ │
│  └──────────────────┬──────────────────────────┘ │
│  ┌──────────────────┴──────────────────────────┐ │
│  │           MyBatis-Plus Mapper (7)             │ │
│  └──────────────────┬──────────────────────────┘ │
└─────────────────────┼────────────────────────────┘
                      │
┌─────────────────────┼────────────────────────────┐
│              MySQL 8.0 (second_hand_shop)         │
│  7 tables: user, category, product, favorite,     │
│            cart_item, order, comment              │
└──────────────────────────────────────────────────┘
```

- **前端**：原生 HTML5 + CSS3 + Vanilla JavaScript (ES6+)，零框架依赖，部署于 `src/main/resources/static/`
- **后端**：Spring Boot 4.1.0 + MyBatis-Plus 3.5.15 + JDK 21
- **认证**：JWT（jjwt 0.12.6），HMAC-SHA 签名，存储于 `localStorage`，请求头 `Authorization` 携带 Token（兼容 `Bearer ` 前缀）
- **数据库**：MySQL 8.0+，utf8mb4 编码

## 2. 项目结构

```
Second_hand_shop/
├── pom.xml
├── mvnw / mvnw.cmd                     # Maven Wrapper
├── src/main/java/com/example/shop/
│   ├── SecondHandShopApplication.java  # 启动入口
│   ├── common/
│   │   ├── JwtUtil.java               # JWT Token 生成/解析/校验
│   │   └── Result.java                # 统一响应封装
│   ├── config/
│   │   ├── WebConfig.java             # CORS、拦截器注册、静态资源映射
│   │   ├── LoginInterceptor.java      # JWT 认证拦截器
│   │   ├── MyBatisPlusConfig.java     # MyBatis-Plus 分页插件
│   │   └── MyMetaObjectHandler.java   # 自动填充 createTime / updateTime
│   ├── controller/
│   │   ├── UserController.java        # 5 endpoints
│   │   ├── CategoryController.java    # 1 endpoint
│   │   ├── ProductController.java     # 7 endpoints
│   │   ├── FavoriteController.java    # 3 endpoints
│   │   ├── CartController.java        # 3 endpoints
│   │   ├── OrderController.java       # 4 endpoints
│   │   ├── CommentController.java     # 2 endpoints
│   │   ├── FileController.java        # 1 endpoint
│   │   └── ViteStubController.java    # HMR 请求消噪
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── ProductRequest.java
│   │   ├── OrderRequest.java
│   │   └── CommentRequest.java
│   ├── entity/
│   │   ├── User.java                  # 表 `user`
│   │   ├── Category.java              # 表 category
│   │   ├── Product.java               # 表 product
│   │   ├── Favorite.java              # 表 favorite
│   │   ├── CartItem.java              # 表 cart_item
│   │   ├── Order.java                 # 表 `order`
│   │   └── Comment.java               # 表 comment
│   ├── mapper/                        # MyBatis-Plus Mapper 接口 (7 个)
│   ├── service/                       # 业务接口 + impl/ 实现 (7 对)
│   └── exception/
│       ├── BusinessException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.properties         # 应用配置
│   ├── init.sql                       # 建表 + 初始数据
│   ├── data.sql                       # 测试数据（可选）
│   └── static/                        # 前端静态资源
│       ├── index.html                 # 首页（商品广场）
│       ├── login.html                 # 登录
│       ├── register.html              # 注册
│       ├── detail.html                # 商品详情
│       ├── publish.html               # 发布商品
│       ├── edit.html                  # 编辑商品
│       ├── cart.html                  # 购物车
│       ├── orders.html                # 订单管理
│       ├── profile.html               # 个人中心
│       ├── css/common.css             # 全局样式 (CSS 变量体系)
│       └── js/
│           ├── api.js                 # API 封装 (22 个方法)
│           └── common.js              # 公共工具函数 (15 个)
├── uploads/                           # 上传文件存储
└── .trae/documents/                   # 文档
```

## 3. API 完整定义

> **Base URL**: `http://localhost:8080`
> **统一响应格式**: `{ "code": 200, "message": "success", "data": {...} }`
> **认证标识**: ✓ = 需 `Authorization` 请求头携带 JWT Token

### 3.1 用户模块 (UserController)

| # | 方法 | 路径 | 认证 | 请求体 | 说明 |
|---|------|------|:----:|--------|------|
| 1 | POST | `/api/user/register` | | `RegisterRequest` | 注册。username 3-20 位，password 6-20 位，BCrypt 加密存储 |
| 2 | POST | `/api/user/login` | | `LoginRequest` | 登录。返回 `{ token, user }`，user 中密码字段已脱敏 |
| 3 | GET | `/api/user/info` | ✓ | — | 获取当前用户信息 |
| 4 | PUT | `/api/user/info` | ✓ | `User` | 修改个人信息（昵称非空校验） |
| 5 | PUT | `/api/user/password` | ✓ | `{ oldPassword, newPassword }` | 修改密码（须验证原密码） |

### 3.2 分类模块 (CategoryController)

| # | 方法 | 路径 | 认证 | 说明 |
|---|------|------|:----:|------|
| 1 | GET | `/api/category/list` | | 获取全部分类（按 `sort_order` 升序） |

### 3.3 商品模块 (ProductController)

| # | 方法 | 路径 | 认证 | 请求体 | 说明 |
|---|------|------|:----:|--------|------|
| 1 | POST | `/api/product` | ✓ | `ProductRequest` | 发布商品，默认 status=1（上架） |
| 2 | GET | `/api/product/list` | | Query 参数 | 分页列表。支持 keyword/categoryId/sort |
| 3 | GET | `/api/product/{id}` | | — | 商品详情。浏览量 +1，仅 status=1 可查 |
| 4 | PUT | `/api/product/{id}` | ✓ | `ProductRequest` | 修改商品（仅卖家） |
| 5 | DELETE | `/api/product/{id}` | ✓ | — | 删除商品（仅卖家） |
| 6 | GET | `/api/product/my` | ✓ | Query 参数 | 我的商品（分页） |
| 7 | PUT | `/api/product/{id}/status` | ✓ | — | 切换上下架：1↔0（仅卖家） |

**商品列表查询参数**:

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| page | int | 1 | 页码 |
| size | int | 10 | 每页条数 |
| keyword | String | — | 标题模糊搜索 |
| categoryId | Integer | — | 分类筛选 |
| sort | String | newest | 排序：`newest` / `price_asc` / `price_desc` |

### 3.4 收藏模块 (FavoriteController)

| # | 方法 | 路径 | 认证 | 说明 |
|---|------|------|:----:|------|
| 1 | POST | `/api/favorite/{productId}` | ✓ | 收藏商品（重复收藏静默成功） |
| 2 | DELETE | `/api/favorite/{productId}` | ✓ | 取消收藏 |
| 3 | GET | `/api/favorite/list` | ✓ | 我的收藏列表 |

### 3.5 购物车模块 (CartController)

| # | 方法 | 路径 | 认证 | 说明 |
|---|------|------|:----:|------|
| 1 | POST | `/api/cart/{productId}` | ✓ | 加入购物车（重复添加静默成功） |
| 2 | DELETE | `/api/cart/{productId}` | ✓ | 移出购物车 |
| 3 | GET | `/api/cart/list` | ✓ | 我的购物车列表 |

### 3.6 订单模块 (OrderController)

| # | 方法 | 路径 | 认证 | 请求体 | 说明 |
|---|------|------|:----:|--------|------|
| 1 | POST | `/api/order` | ✓ | `OrderRequest { productId }` | 创建订单。校验：商品存在、非卖家本人、商品在售 |
| 2 | GET | `/api/order/list` | ✓ | Query: page, size | 我买的订单（分页） |
| 3 | GET | `/api/order/sold` | ✓ | Query: page, size | 我卖的订单（分页） |
| 4 | PUT | `/api/order/{id}/status` | ✓ | `{ status }` | 更新订单状态（状态机控制） |

### 3.7 评论模块 (CommentController)

| # | 方法 | 路径 | 认证 | 请求体 | 说明 |
|---|------|------|:----:|--------|------|
| 1 | POST | `/api/comment` | ✓ | `CommentRequest` | 发表评论 |
| 2 | GET | `/api/comment/product/{productId}` | | — | 某商品的评论列表（按时间降序） |

### 3.8 文件上传 (FileController)

| # | 方法 | 路径 | 认证 | 说明 |
|---|------|------|:----:|------|
| 1 | POST | `/api/upload` | ✓ | multipart/form-data，字段名 `file`，最大 10MB。存储至 `./uploads/`，返回路径 `/uploads/<uuid>.<ext>` |

### 3.9 API 统计

| 模块 | 端点数 | 公开 | 需认证 |
|------|--------|:----:|:------:|
| 用户 | 5 | 2 | 3 |
| 分类 | 1 | 1 | 0 |
| 商品 | 7 | 2 | 5 |
| 收藏 | 3 | 0 | 3 |
| 购物车 | 3 | 0 | 3 |
| 订单 | 4 | 0 | 4 |
| 评论 | 2 | 1 | 1 |
| 文件 | 1 | 0 | 1 |
| **合计** | **27** | **6** | **21** |

> 注：ViteStubController 不计入业务 API 统计（仅用于开发环境下消噪 Vite HMR 请求）。

## 4. 安全架构

### 4.1 认证流程

```
用户登录 → POST /api/user/login
       ↓
Service 校验用户名 + BCrypt 密码
       ↓
JwtUtil.generateToken(userId, username) → JWT Token
       ↓
前端存入 localStorage('token')
       ↓
后续请求：api.js 自动注入 Authorization 请求头
       ↓
LoginInterceptor.preHandle() 校验 Token 有效性
       ↓ 有效 → 放行到 Controller
       ↓ 无效 → 返回 401 { code: 401, message: "请先登录" }
```

### 4.2 JWT 配置

| 配置项 | 值 |
|--------|-----|
| 密钥 | `campus-second-hand-shop-secret-key-2026` |
| 算法 | HMAC-SHA |
| 有效期 | 24 小时 (86400000ms) |
| Claims | `userId` (Long), `username` (String), `iat`, `exp` |

### 4.3 拦截器排除路径

以下路径不进行 JWT 校验，可直接访问：

- `/api/user/register` — 用户注册
- `/api/user/login` — 用户登录
- `/api/category/**` — 分类接口
- `/api/product/list` — 商品列表
- `/api/product/*` — 单个商品详情（通配符，仅匹配一级路径如 `/api/product/123`）
- `/api/comment/product/**` — 商品评论列表

### 4.4 CORS 配置

| 配置项 | 值 |
|--------|-----|
| 路径 | `/**` |
| 允许来源 | `*` (allowedOriginPatterns) |
| 允许方法 | GET, POST, PUT, DELETE, OPTIONS |
| 允许请求头 | `*` |
| 允许凭证 | true |
| 预检缓存 | 3600s |

### 4.5 密码安全

- 注册/修改密码：BCrypt 加密存储
- 登录：BCrypt `matches()` 验证
- 响应脱敏：所有返回 `User` 对象的接口均在返回前执行 `user.setPassword(null)`

## 5. 数据模型

### 5.1 ER 图

```
USER (用户)
  ├── 1:N ──── PRODUCT (商品) ──── N:1 ──── CATEGORY (分类)
  ├── 1:N ──── FAVORITE (收藏)
  ├── 1:N ──── CART_ITEM (购物车)
  ├── 1:N ──── ORDER (订单 - 买家)
  ├── 1:N ──── ORDER (订单 - 卖家)
  └── 1:N ──── COMMENT (评论)
                  │
                  N:1 ──── PRODUCT
                  N:1 ──── ORDER
```

### 5.2 表结构

#### user (用户)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO | 主键 |
| username | VARCHAR | 用户名（唯一） |
| password | VARCHAR | BCrypt 加密密码 |
| nickname | VARCHAR | 昵称 |
| phone | VARCHAR | 手机号 |
| avatar | VARCHAR | 头像 |
| school | VARCHAR | 学校 |
| create_time | DATETIME | 创建时间（自动填充） |
| update_time | DATETIME | 更新时间（自动填充） |

#### category (分类)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INT PK AUTO | 主键 |
| name | VARCHAR | 分类名称 |
| sort_order | INT | 排序号 |

> 初始分类：数码电子、书籍教材、生活用品、服饰鞋包、运动户外、其他

#### product (商品)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO | 主键 |
| title | VARCHAR | 商品标题 |
| description | TEXT | 商品描述 |
| price | DECIMAL(10,2) | 售价 |
| original_price | DECIMAL(10,2) | 原价 |
| images | VARCHAR | 图片路径（逗号分隔或 JSON） |
| category_id | INT FK | 分类 ID |
| seller_id | BIGINT FK | 卖家 ID |
| status | INT | 1=在售 / 0=下架 / 2=已售 |
| condition | INT | 1=全新 / 2=几乎全新 / 3=轻微使用 / 4=明显使用 |
| view_count | INT | 浏览量 |
| create_time | DATETIME | 创建时间（自动填充） |
| update_time | DATETIME | 更新时间（自动填充） |

#### favorite (收藏)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO | 主键 |
| user_id | BIGINT FK | 用户 ID |
| product_id | BIGINT FK | 商品 ID |
| create_time | DATETIME | 收藏时间 |

> 唯一约束：(user_id, product_id)

#### cart_item (购物车)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO | 主键 |
| user_id | BIGINT FK | 用户 ID |
| product_id | BIGINT FK | 商品 ID |
| create_time | DATETIME | 加入时间 |

> 唯一约束：(user_id, product_id)

#### order (订单)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO | 主键 |
| order_no | VARCHAR(16) | 订单号（UUID 前 16 位） |
| buyer_id | BIGINT FK | 买家 ID |
| seller_id | BIGINT FK | 卖家 ID |
| product_id | BIGINT FK | 商品 ID |
| amount | DECIMAL(10,2) | 交易金额 |
| status | INT | 0=待付款 / 1=已付款 / 2=已发货 / 3=已完成 / 4=已取消 |
| create_time | DATETIME | 创建时间（自动填充） |
| update_time | DATETIME | 更新时间（自动填充） |

#### comment (评论)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO | 主键 |
| user_id | BIGINT FK | 评论用户 ID |
| product_id | BIGINT FK | 商品 ID |
| order_id | BIGINT FK | 关联订单 ID |
| content | TEXT | 评论内容 |
| rating | INT | 评分 |
| create_time | DATETIME | 评论时间 |

## 6. 核心业务逻辑

### 6.1 订单状态机

```
待付款(0)
  ├── 买家付款       → 已付款(1)
  └── 买家取消       → 已取消(4) + 商品恢复上架

已付款(1)
  └── 卖家发货       → 已发货(2)

已发货(2)
  └── 买家确认收货    → 已完成(3)
```

- 买家可操作：0→1（付款）、0→4（取消）、2→3（确认收货）
- 卖家可操作：1→2（发货）
- 取消订单时自动将商品状态恢复为 1（上架）
- 创建订单时自动将商品状态设为 2（已售）

### 6.2 商品状态管理

```
发布商品 → status = 1（上架）, viewCount = 0
上架 ⇄ 下架：status 在 1 和 0 之间切换（toggleStatus）
买家下单 → status = 2（已售）
买家取消订单 → status 恢复为 1（上架）
```

- 仅 `status = 1` 的商品可查看详情，其他状态返回"商品不存在"
- 仅卖家本人可修改、删除、切换上下架

### 6.3 下单校验

创建订单时的三重校验：

1. 商品必须存在于数据库
2. 买家不能购买自己的商品（`sellerId ≠ buyerId`）
3. 商品必须处于上架状态（`status = 1`）

### 6.4 密码修改

- 须提供正确的原密码（BCrypt 验证）
- 新密码通过 BCrypt 加密存储
- 与用户信息修改分离（独立接口 `/api/user/password`）

## 7. 前端架构

### 7.1 技术选型

| 项 | 选择 |
|----|------|
| 架构模式 | 多页应用 (MPA)，`window.location.href` 路由 |
| HTML | 原生 HTML5 |
| CSS | 手写 CSS，CSS 变量体系，零框架／零预处理器 |
| JavaScript | 原生 ES6+，零框架依赖 |
| 图片 | 调用 AI 占位图 API 生成商品封面 |

### 7.2 页面路由

| 路由 | 文件 | 功能 |
|------|------|------|
| `/` `/index.html` | index.html | 首页商品广场 |
| `/login.html` | login.html | 登录，支持 `?redirect=` 回跳 |
| `/register.html` | register.html | 注册 |
| `/detail.html?id={id}` | detail.html | 商品详情 + 评论区 |
| `/publish.html` | publish.html | 发布商品 + 图片上传 |
| `/edit.html?id={id}` | edit.html | 编辑商品 |
| `/cart.html` | cart.html | 购物车 + 批量结算 |
| `/orders.html` | orders.html | 我买的/我卖的，状态操作 |
| `/profile.html` | profile.html | 个人中心 + 商品管理 + 密码修改 |

### 7.3 API 通信层

`js/api.js` 封装了 22 个 API 方法，核心 `request(url, options)` 函数：

- 自动从 `localStorage` 获取 Token 并注入 `Authorization` 请求头
- 响应 `code !== 200` 时自动抛出异常
- 使用标准 `fetch()` API

另有 3 个接口在页面中直接 `fetch` 调用（未封装在 `api.js` 中）：
- 图片上传：`POST /api/upload`
- 上下架切换：`PUT /api/product/{id}/status`
- 修改密码：`PUT /api/user/password`

### 7.4 公共工具函数

`js/common.js` 提供 15 个工具函数：

| 函数 | 用途 |
|------|------|
| `isLoggedIn()` | 检查登录状态 |
| `showToast(msg, type)` | Toast 通知（2s 自动消失） |
| `getCategoryEmoji(catId)` | 分类 ID → emoji |
| `getConditionText(c)` | 成色码 → 中文描述 |
| `getOrderStatus(status)` | 订单状态码 → 文本 + CSS class |
| `getParam(name)` | URL query 参数解析 |
| `formatPrice(p)` | 价格格式化（2 位小数） |
| `getAvatarLetter(name)` | 用户名首字（头像缩写） |
| `getProductImage(title, id)` | 生成商品占位图 URL |
| `randomViews()` | 随机浏览量 |
| `renderTabBar(active)` | 渲染底部 TabBar |
| `requireLogin()` | 跳转登录页 |
| `logout()` | 退出登录 |
| `withAuth(callback)` | 鉴权包装器 |

## 8. 关键配置

### 8.1 数据库

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/second_hand_shop
    ?useUnicode=true&characterEncoding=UTF-8
    &serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=123456
spring.sql.init.mode=never
```

### 8.2 MyBatis-Plus

| 配置 | 值 |
|------|-----|
| Mapper 扫描 | `classpath*:/mapper/**/*.xml` |
| 下划线转驼峰 | true |
| SQL 日志 | StdOutImpl |
| 主键策略 | AUTO（数据库自增） |
| 分页插件 | PaginationInnerInterceptor (MySQL) |
| 自动填充 | `createTime` / `updateTime` |

### 8.3 文件上传

| 配置 | 值 |
|------|-----|
| 最大文件大小 | 10MB |
| 存储路径 | `./uploads` |
| 访问映射 | `/uploads/**` → `file:./uploads/` |

## 9. 响应与异常处理

### 9.1 统一响应体

```java
public class Result<T> {
    private Integer code;    // 200=成功, 401=未登录, 500=服务器错误
    private String message;  // 提示信息
    private T data;          // 响应数据
}
```

### 9.2 异常处理

| 异常类型 | 处理方式 |
|----------|----------|
| `BusinessException` | 使用异常自带的 code 和 message |
| 其他 `Exception` | 统一返回 `code=500, message="服务器内部错误"` |
| Token 校验失败 | 拦截器直接返回 `code=401, message="请先登录"` |
