# 校园二手交易平台

面向在校大学生的校园二手交易平台，提供闲置物品买卖、收藏、评论一站式服务。前后端一体化架构，后端 Spring Boot + MyBatis-Plus + MySQL（27 个 REST API），前端原生 HTML/CSS/JS 多页应用。

## 功能概览

- **用户系统**：注册、登录（JWT 认证 24h）、个人信息管理、修改密码
- **商品广场**：分类导航、关键词搜索、多维度排序（最新/价格升降）、分页浏览
- **商品管理**：发布/编辑/下架/删除商品，支持图片上传（最大 10MB）
- **收藏**：一键收藏/取消，个人中心查看收藏列表
- **购物车**：加购、勾选、实时合计、批量结算
- **订单流程**：下单 → 付款 → 发货 → 确认收货 → 评价，完整交易闭环
- **评论系统**：5 星评分 + 文字评论

### 前端页面

| 页面   | 路由                    | 功能                    |
| ---- | --------------------- | --------------------- |
| 首页   | `/` `index.html`      | 搜索、分类 Tab、商品网格、分页     |
| 商品详情 | `detail.html?id={id}` | 图片、详情、收藏/加购/立即购买、评论区  |
| 登录   | `login.html`          | 登录表单，支持 redirect 回跳   |
| 注册   | `register.html`       | 注册（用户名+密码+昵称必填）       |
| 发布商品 | `publish.html`        | 表单填写 + 图片上传           |
| 编辑商品 | `edit.html?id={id}`   | 预填表单，支持替换图片           |
| 购物车  | `cart.html`           | 商品列表、勾选结算、批量下单        |
| 订单   | `orders.html`         | "我买的"/"我卖的"双 Tab，状态操作 |
| 个人中心 | `profile.html`        | 资料编辑、收藏管理、商品管理、修改密码   |

## 技术栈

| 层级   | 技术                                  | 版本     |
| ---- | ----------------------------------- | ------ |
| 后端框架 | Spring Boot                         | 4.1.0  |
| ORM  | MyBatis-Plus                        | 3.5.15 |
| 数据库  | MySQL                               | 8.0+   |
| 认证   | JWT (jjwt, HMAC-SHA)                | 0.12.6 |
| 密码加密 | BCrypt (Spring Security Crypto)     | —      |
| 参数校验 | Jakarta Validation                  | —      |
| 构建工具 | Maven (mvnw)                        | —      |
| JDK  | 21                                  | —      |
| 前端   | 原生 HTML5 + CSS3 + JavaScript (ES6+) | —      |

## 项目结构

```
Second_hand_shop/
├── pom.xml
├── mvnw / mvnw.cmd
├── src/main/java/com/example/shop/
│   ├── SecondHandShopApplication.java
│   ├── common/                     # JwtUtil, Result
│   ├── config/                     # CORS, 拦截器, MyBatis-Plus, 时间填充
│   ├── controller/                 # 9 个 REST 控制器 (27 端点)
│   ├── dto/                        # 5 个请求体 DTO
│   ├── entity/                     # 7 个数据库实体
│   ├── mapper/                     # 7 个 MyBatis-Plus Mapper
│   ├── service/                    # 7 对业务接口 + impl
│   └── exception/                  # BusinessException, 全局异常处理
├── src/main/resources/
│   ├── application.properties
│   ├── init.sql                    # 建表 + 初始数据
│   ├── data.sql                    # 测试数据（可选）
│   └── static/                     # 前端 9 页面 + css + js
├── uploads/                        # 上传文件存储
├── .trae/documents/                # PRD + 技术架构文档
└── README.md
```

## 环境要求

- JDK 21+
- MySQL 8.0+
- Maven 3.8+

## 快速开始

### 1. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS second_hand_shop DEFAULT CHARACTER SET utf8mb4;
```

### 2. 修改数据库配置

编辑 `src/main/resources/application.properties`：

```properties
spring.datasource.username=你的用户名
spring.datasource.password=你的密码
```

### 3. 初始化数据

```bash
# 建表 + 初始分类 + admin 用户
mysql -u root -p < src/main/resources/init.sql

# （可选）测试数据：98 商品 / 10 用户 / 收藏 / 购物车 / 订单 / 评论
mysql -u root -p < src/main/resources/data.sql
```

### 4. 启动

```bash
mvnw spring-boot:run
```

服务运行在 <http://localhost:8080>

### 5. 测试账户

| 用户名      | 密码     | 角色   |
| -------- | ------ | ---- |
| admin    | 123456 | 管理员  |
| zhangsan | 123456 | 普通用户 |
| lisi     | 123456 | 普通用户 |
| wangwu   | 123456 | 普通用户 |
| zhaoliu  | 123456 | 普通用户 |
| sunqi    | 123456 | 普通用户 |
| zhouba   | 123456 | 普通用户 |
| wujiu    | 123456 | 普通用户 |
| zhengshi | 123456 | 普通用户 |
| xiaohong | 123456 | 普通用户 |

## API 文档

> **Base URL**: `http://localhost:8080`
> **响应格式**: `{ "code": 200, "message": "success", "data": {...} }`
> **认证标识**: ✓ = 需请求头 `Authorization` 携带 JWT Token（兼容 `Bearer `  前缀）

### 用户模块

| 方法   | 路径                   |   认证   | 说明                      |
| ---- | -------------------- | :----: | ----------------------- |
| POST | `/api/user/register` | <br /> | 注册                      |
| POST | `/api/user/login`    | <br /> | 登录，返回 `{ token, user }` |
| GET  | `/api/user/info`     |    ✓   | 个人信息                    |
| PUT  | `/api/user/info`     |    ✓   | 修改个人信息                  |
| PUT  | `/api/user/password` |    ✓   | 修改密码（须验证原密码）            |

### 分类模块

| 方法  | 路径                   |   认证   | 说明                |
| --- | -------------------- | :----: | ----------------- |
| GET | `/api/category/list` | <br /> | 全部分类（6 个分类按排序号排列） |

### 商品模块

| 方法     | 路径                         |   认证   | 说明                |
| ------ | -------------------------- | :----: | ----------------- |
| POST   | `/api/product`             |    ✓   | 发布商品              |
| GET    | `/api/product/list`        | <br /> | 商品列表（分页/搜索/分类/排序） |
| GET    | `/api/product/{id}`        | <br /> | 商品详情（浏览量 +1）      |
| PUT    | `/api/product/{id}`        |    ✓   | 修改商品（仅卖家）         |
| DELETE | `/api/product/{id}`        |    ✓   | 删除商品（仅卖家）         |
| GET    | `/api/product/my`          |    ✓   | 我的商品（分页）          |
| PUT    | `/api/product/{id}/status` |    ✓   | 切换上下架（仅卖家）        |

**商品列表参数：**

| 参数         | 默认值    | 说明                                    |
| ---------- | ------ | ------------------------------------- |
| page       | 1      | 页码                                    |
| size       | 10     | 每页条数                                  |
| keyword    | —      | 标题模糊搜索                                |
| categoryId | —      | 分类筛选                                  |
| sort       | newest | `newest` / `price_asc` / `price_desc` |

### 收藏模块

| 方法     | 路径                          |  认证 | 说明          |
| ------ | --------------------------- | :-: | ----------- |
| POST   | `/api/favorite/{productId}` |  ✓  | 收藏（重复收藏无影响） |
| DELETE | `/api/favorite/{productId}` |  ✓  | 取消收藏        |
| GET    | `/api/favorite/list`        |  ✓  | 我的收藏        |

### 购物车模块

| 方法     | 路径                      |  认证 | 说明             |
| ------ | ----------------------- | :-: | -------------- |
| POST   | `/api/cart/{productId}` |  ✓  | 加入购物车（重复添加无影响） |
| DELETE | `/api/cart/{productId}` |  ✓  | 移出购物车          |
| GET    | `/api/cart/list`        |  ✓  | 我的购物车          |

### 订单模块

| 方法   | 路径                       |  认证 | 说明                        |
| ---- | ------------------------ | :-: | ------------------------- |
| POST | `/api/order`             |  ✓  | 下单（body: `{ productId }`） |
| GET  | `/api/order/list`        |  ✓  | 我买的（分页）                   |
| GET  | `/api/order/sold`        |  ✓  | 我卖的（分页）                   |
| PUT  | `/api/order/{id}/status` |  ✓  | 更新状态（body: `{ status }`）  |

**订单状态流转：**

```
待付款(0)
  ├── 买家付款       → 已付款(1)
  └── 买家取消       → 已取消(4) [商品恢复上架]

已付款(1)
  └── 卖家发货       → 已发货(2)

已发货(2)
  └── 买家确认收货    → 已完成(3)
```

| 状态码 | 状态  | 徽章色 | 可操作角色     |
| --- | --- | :-: | --------- |
| 0   | 待付款 |  灰  | 买家（付款/取消） |
| 1   | 已付款 |  蓝  | 卖家（发货）    |
| 2   | 已发货 |  橙  | 买家（确认收货）  |
| 3   | 已完成 |  绿  | —         |
| 4   | 已取消 |  红  | —         |

### 评论模块

| 方法   | 路径                                 |   认证   | 说明                                           |
| ---- | ---------------------------------- | :----: | -------------------------------------------- |
| POST | `/api/comment`                     |    ✓   | 发表评论（body: `{ productId, content, rating }`） |
| GET  | `/api/comment/product/{productId}` | <br /> | 商品评论列表（按时间降序）                                |

### 文件上传

| 方法   | 路径            |  认证 | 说明                      |
| ---- | ------------- | :-: | ----------------------- |
| POST | `/api/upload` |  ✓  | 上传图片，字段名 `file`，最大 10MB |

## 数据库设计

| 表名          | 实体  | 核心字段                                                                                                                         |
| ----------- | --- | ---------------------------------------------------------------------------------------------------------------------------- |
| `user`      | 用户  | username, password(BCrypt), nickname, phone, avatar, school                                                                  |
| `category`  | 分类  | name, sort\_order（6 个分类：数码电子/书籍教材/生活用品/服饰鞋包/运动户外/其他）                                                                         |
| `product`   | 商品  | title, description, price, originalPrice, images, categoryId, sellerId, status(1=在售/0=下架/2=已售), condition(1-4 成色), viewCount |
| `favorite`  | 收藏  | userId, productId（唯一约束）                                                                                                      |
| `cart_item` | 购物车 | userId, productId（唯一约束）                                                                                                      |
| `order`     | 订单  | orderNo(UUID 16 位), buyerId, sellerId, productId, amount, status(0-4)                                                        |
| `comment`   | 评论  | userId, productId, orderId, content, rating                                                                                  |

## 设计风格

| 维度  | 规范                       |
| --- | ------------------------ |
| 主色  | 靛蓝 `#4F46E5`             |
| 强调色 | 琥珀 `#F59E0B`             |
| 背景  | 浅灰 `#F1F5F9`             |
| 卡片  | 白色 `#FFFFFF`，圆角 12px，轻阴影 |

## 相关文档

- [产品需求文档](.trae/documents/prd.md)
- [技术架构文档](.trae/documents/tech-architecture.md)

