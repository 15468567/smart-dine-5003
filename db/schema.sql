-- ============================================================================
-- Smart Dine - restaurant_system_db 数据库重构脚本
-- 基于组员初版（members / member_points_log / dish_categories / dishes / cart_items）
-- 重构内容：
--   1. 新增 orders / order_items / order_status_logs / payments / admins（补业务闭环）
--   2. cart_items 增加 (user_id, dish_id, spec_info) 唯一键，防止重复加购产生冗余行
--   3. dishes 单列索引 idx_category_id 升级为联合索引 idx_category_status (category_id, status)
--   4. orders 建 (user_id, status) 与 (status, created_at) 索引支撑高频查询
-- 字符集统一 utf8mb4 / utf8mb4_unicode_ci，引擎 InnoDB，满足 3NF
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `restaurant_system_db`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `restaurant_system_db`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------------------------------------------------------
-- 1. 会员表 - 【会员登录模块】（保留原表结构）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `members`;
CREATE TABLE `members` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会员唯一ID（主键）',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号（登录账号唯一标识）',
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码哈希值（BCrypt 加密存储）',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会员昵称',
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像图片URL地址',
  `points_balance` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '当前可用积分余额',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '账号状态 (1: 正常, 0: 禁用)',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '信息更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员表 - 会员登录模块';

-- ----------------------------------------------------------------------------
-- 2. 积分流水表 - 【会员积分模块】（保留原表结构）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `member_points_log`;
CREATE TABLE `member_points_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '流水唯一ID（主键）',
  `user_id` bigint NOT NULL COMMENT '关联会员ID',
  `change_type` tinyint NOT NULL COMMENT '变动类型 (1: 获得积分, 2: 消费/扣除积分)',
  `points` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '变动积分数（正数）',
  `balance_after` decimal(10,2) NOT NULL COMMENT '变动后的积分余额',
  `source_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务来源类型 (e.g. order_pay, sign_in, admin_adjust)',
  `source_id` bigint DEFAULT NULL COMMENT '关联业务ID (如订单ID)',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注说明',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流水记录时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  CONSTRAINT `fk_points_member` FOREIGN KEY (`user_id`) REFERENCES `members` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分流水表';

-- ----------------------------------------------------------------------------
-- 3. 菜品分类表 - 【点餐列表模块】（保留原表结构）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `dish_categories`;
CREATE TABLE `dish_categories` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '分类唯一ID（主键）',
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序权重（数字越小越靠前）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 (1: 显示, 0: 隐藏)',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品分类表';

-- ----------------------------------------------------------------------------
-- 4. 菜品表 - 【点餐列表模块】（索引优化：单列 -> 联合索引）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `dishes`;
CREATE TABLE `dishes` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜品唯一ID（主键）',
  `category_id` int NOT NULL COMMENT '关联菜品分类ID',
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜品名称',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '菜品详细介绍/口味说明',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '菜品价格（元）',
  `image_url` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '菜品展示图片URL',
  `stock` int NOT NULL DEFAULT '0' COMMENT '当前库存数量',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '上架状态 (1: 上架销售, 0: 已下架)',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_status` (`category_id`,`status`),
  CONSTRAINT `fk_dish_category` FOREIGN KEY (`category_id`) REFERENCES `dish_categories` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品表';

-- ----------------------------------------------------------------------------
-- 5. 购物车表 - 【购物车模块】（增加唯一键防止重复行）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `cart_items`;
CREATE TABLE `cart_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车项ID（主键）',
  `user_id` bigint NOT NULL COMMENT '关联会员ID',
  `dish_id` bigint NOT NULL COMMENT '关联菜品ID',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '选购数量',
  `spec_info` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '菜品规格/口味偏好 (如：微辣、少冰，JSON格式)',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入购物车时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_dish_spec` (`user_id`,`dish_id`,`spec_info`(191)),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_dish_id` (`dish_id`),
  CONSTRAINT `fk_cart_dish` FOREIGN KEY (`dish_id`) REFERENCES `dishes` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_cart_member` FOREIGN KEY (`user_id`) REFERENCES `members` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ----------------------------------------------------------------------------
-- 6. 订单主表 - 【订单模块】（新增）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID（主键）',
  `order_no` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单号（业务幂等键，全局唯一）',
  `user_id` bigint NOT NULL COMMENT '下单会员ID',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额（元）',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '订单状态 (0: 待支付, 1: 已支付, 2: 制作中, 3: 已完成, 4: 已取消)',
  `points_earned` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '本单获得积分',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '订单备注',
  `paid_at` timestamp NULL DEFAULT NULL COMMENT '支付完成时间',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_status` (`user_id`,`status`),
  KEY `idx_status_created` (`status`,`created_at`),
  CONSTRAINT `fk_order_member` FOREIGN KEY (`user_id`) REFERENCES `members` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ----------------------------------------------------------------------------
-- 7. 订单明细表 - 【订单模块】（新增，价格/名称快照保证历史订单不受菜品改价影响）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID（主键）',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `dish_id` bigint NOT NULL COMMENT '关联菜品ID',
  `dish_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '下单时菜品名称（快照）',
  `dish_price` decimal(10,2) NOT NULL COMMENT '下单时单价（快照）',
  `quantity` int NOT NULL COMMENT '购买数量',
  `spec_info` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '规格/口味偏好',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  CONSTRAINT `fk_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ----------------------------------------------------------------------------
-- 8. 订单状态日志表 - 【订单模块】（新增，参考 TastyIgniter 状态历史设计）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `order_status_logs`;
CREATE TABLE `order_status_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID（主键）',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `from_status` tinyint DEFAULT NULL COMMENT '变更前状态',
  `to_status` tinyint NOT NULL COMMENT '变更后状态',
  `operator_type` tinyint NOT NULL DEFAULT '1' COMMENT '操作者类型 (1: 会员, 2: 管理员, 3: 系统)',
  `operator_id` bigint DEFAULT NULL COMMENT '操作者ID',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  CONSTRAINT `fk_log_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单状态变更日志表';

-- ----------------------------------------------------------------------------
-- 9. 支付记录表 - 【支付模块】（新增，课程项目使用 mock 渠道）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付记录ID（主键）',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `pay_no` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '支付流水号（幂等键，全局唯一）',
  `amount` decimal(10,2) NOT NULL COMMENT '支付金额（元）',
  `channel` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'mock' COMMENT '支付渠道 (mock/wechat/alipay)',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '支付状态 (0: 待支付, 1: 成功, 2: 失败)',
  `paid_at` timestamp NULL DEFAULT NULL COMMENT '支付完成时间',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pay_no` (`pay_no`),
  KEY `idx_order_id` (`order_id`),
  CONSTRAINT `fk_pay_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付记录表';

-- ----------------------------------------------------------------------------
-- 10. 管理员表 - 【管理端模块】（新增，与会员表分离保持范式）
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS `admins`;
CREATE TABLE `admins` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '管理员ID（主键）',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录用户名',
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码哈希值（BCrypt）',
  `role` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'admin' COMMENT '角色 (admin: 管理员)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态 (1: 启用, 0: 停用)',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

SET FOREIGN_KEY_CHECKS = 1;
