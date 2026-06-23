-- =============================================
-- 校园二手交易平台 - 数据库初始化脚本
-- 运行环境: MySQL 8.0+
-- 运行方式: mysql -u root -p --default-character-set=utf8mb4 < init.sql
-- 注意事项:
--   1. 数据库编码必须为 utf8mb4，否则中文会乱码
--   2. 此脚本可重复执行（使用 IF NOT EXISTS / INSERT IGNORE）
--   3. 测试数据请另外执行 data.sql
-- =============================================

-- 0. 建库
CREATE DATABASE IF NOT EXISTS second_hand_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE second_hand_shop;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt)',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(500) COMMENT '头像URL',
    school VARCHAR(100) COMMENT '学校',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间'
);

-- 2. 商品分类表
CREATE TABLE IF NOT EXISTS category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    sort_order INT DEFAULT 0 COMMENT '排序'
);

-- 3. 商品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) COMMENT '原价',
    images TEXT COMMENT '图片(JSON数组)',
    category_id INT COMMENT '分类ID',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    status INT DEFAULT 1 COMMENT '状态:1=在售 0=下架 2=已售',
    `condition` INT DEFAULT 1 COMMENT '成色:1=全新 2=几乎全新 3=轻微使用 4=明显使用',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间'
);

-- 4. 收藏表
CREATE TABLE IF NOT EXISTS favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE(user_id, product_id)
);

-- 5. 购物车表
CREATE TABLE IF NOT EXISTS cart_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    UNIQUE(user_id, product_id)
);

-- 6. 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    buyer_id BIGINT NOT NULL COMMENT '买家ID',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    status INT DEFAULT 0 COMMENT '状态:0=待付款 1=已付款 2=已发货 3=已完成 4=已取消',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间'
);

-- 7. 评论表
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    order_id BIGINT COMMENT '订单ID',
    content TEXT NOT NULL COMMENT '评论内容',
    rating INT DEFAULT 5 COMMENT '评分(1-5)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间'
);

-- =============================================
-- 初始数据
-- =============================================

-- 商品分类（INSERT IGNORE 避免重复执行报错）
INSERT IGNORE INTO category (name, sort_order) VALUES ('数码电子', 1);
INSERT IGNORE INTO category (name, sort_order) VALUES ('书籍教材', 2);
INSERT IGNORE INTO category (name, sort_order) VALUES ('生活用品', 3);
INSERT IGNORE INTO category (name, sort_order) VALUES ('服饰鞋包', 4);
INSERT IGNORE INTO category (name, sort_order) VALUES ('运动户外', 5);
INSERT IGNORE INTO category (name, sort_order) VALUES ('其他', 6);

-- 测试用户（密码: 123456 / BCrypt加密）
INSERT IGNORE INTO `user` (username, password, nickname, phone, school) VALUES
('admin', '$2a$10$nXTqACWY3ps6OCVBKEwguOd/6g/M9pqNQdxQ5z.KGVjwe8iWI008G', '管理员', '13800000000', 'XX大学');
