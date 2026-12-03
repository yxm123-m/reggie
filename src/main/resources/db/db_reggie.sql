-- ============================================================
-- 瑞吉外卖 数据库脚本（第10章 登录管理所需部分）
-- 使用方式：mysql -uroot -p < db_reggie.sql
--          或在 Navicat / MySQL Workbench 中直接执行本文件
-- ============================================================

CREATE DATABASE IF NOT EXISTS `reggie` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `reggie`;

-- Windows 下 mysql 客户端默认字符集可能不是 utf8mb4，会报 Data too long，这里强制指定
SET NAMES utf8mb4;

DROP TABLE IF EXISTS `employee`;

CREATE TABLE `employee` (
  `id` bigint NOT NULL COMMENT '主键',
  `name` varchar(32) NOT NULL COMMENT '姓名',
  `username` varchar(32) NOT NULL COMMENT '用户名',
  `password` varchar(64) NOT NULL COMMENT '密码（MD5）',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `sex` char(2) NOT NULL COMMENT '性别',
  `id_number` varchar(18) NOT NULL COMMENT '身份证号',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态 0:禁用，1:正常',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `create_user` bigint NOT NULL COMMENT '创建人',
  `update_user` bigint NOT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工信息';

-- 初始账号：admin / Admin@123456、test / Test@123456（均为 8 位以上且含特殊字符，符合密码策略）
-- 密码存的是 MD5，区分大小写：Admin@123456 与 admin@123456 不是同一个密码
INSERT INTO `employee` (`id`, `name`, `username`, `password`, `phone`, `sex`, `id_number`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
VALUES
  (1, '管理员', 'admin', '0f2797f2182804d0cc7f0b85d254c146', '13812312312', '1', '110101199001010047', 1, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1),
  (2, '测试员工', 'test', 'aff8c7c4f8d9fab3bb7322ea79cc5170', '13800000000', '1', '110101199001010011', 0, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);

-- ------------------------------------------------------------
-- 10.3.2 分类管理
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `category`;

CREATE TABLE `category` (
  `id` bigint NOT NULL COMMENT '主键',
  `type` int DEFAULT NULL COMMENT '类型 1 菜品分类 2 套餐分类',
  `name` varchar(64) NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT '0' COMMENT '顺序',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  `create_user` bigint NOT NULL COMMENT '创建人',
  `update_user` bigint NOT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品及套餐分类';

INSERT INTO `category` (`id`, `type`, `name`, `sort`, `create_time`, `update_time`, `create_user`, `update_user`)
VALUES
  (1397844263642378242, 1, '酒水饮料', 10, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1),
  (1397844303408574465, 1, '传统主食', 20, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1),
  (1397844339607359490, 1, '川湘菜', 30, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1),
  (1397844355637895169, 2, '商务套餐', 10, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1),
  (1397844370818252802, 2, '人气套餐', 20, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 1, 1);

-- ------------------------------------------------------------
-- 10.3.3 菜品管理
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dish`;
CREATE TABLE `dish` (
  `id` bigint NOT NULL COMMENT '主键',
  `name` varchar(64) NOT NULL COMMENT '菜品名称',
  `category_id` bigint NOT NULL COMMENT '菜品分类id',
  `price` decimal(10,2) DEFAULT NULL COMMENT '菜品价格',
  `image` varchar(255) DEFAULT NULL COMMENT '图片',
  `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
  `status` int DEFAULT '1' COMMENT '0 停售 1 起售',
  `sort` int DEFAULT '0' COMMENT '顺序',
  `create_time` datetime NOT NULL,
  `update_time` datetime NOT NULL,
  `create_user` bigint NOT NULL,
  `update_user` bigint NOT NULL,
  `is_deleted` int DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_dish_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品管理';

DROP TABLE IF EXISTS `dish_flavor`;
CREATE TABLE `dish_flavor` (
  `id` bigint NOT NULL,
  `dish_id` bigint NOT NULL COMMENT '菜品',
  `name` varchar(64) DEFAULT NULL COMMENT '口味名称',
  `value` varchar(500) DEFAULT NULL COMMENT '口味数据list',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品口味关系表';

-- ------------------------------------------------------------
-- 10.3.4 套餐管理
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `setmeal`;
CREATE TABLE `setmeal` (
  `id` bigint NOT NULL,
  `category_id` bigint NOT NULL COMMENT '套餐分类',
  `name` varchar(64) NOT NULL COMMENT '套餐名称',
  `price` decimal(10,2) NOT NULL COMMENT '套餐价格',
  `status` int DEFAULT '1' COMMENT '状态 0:停用 1:启用',
  `code` varchar(32) DEFAULT NULL COMMENT '编码',
  `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
  `image` varchar(255) DEFAULT NULL COMMENT '图片',
  `sort` int DEFAULT '0',
  `create_time` datetime NOT NULL,
  `update_time` datetime NOT NULL,
  `create_user` bigint NOT NULL,
  `update_user` bigint NOT NULL,
  `is_deleted` int DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_setmeal_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐';

DROP TABLE IF EXISTS `setmeal_dish`;
CREATE TABLE `setmeal_dish` (
  `id` bigint NOT NULL,
  `setmeal_id` bigint DEFAULT NULL COMMENT '套餐id',
  `dish_id` bigint DEFAULT NULL COMMENT '菜品id',
  `name` varchar(32) DEFAULT NULL COMMENT '菜品名称 （冗余字段）',
  `price` decimal(10,2) DEFAULT NULL COMMENT '菜品单价',
  `copies` int DEFAULT NULL COMMENT '菜品份数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐菜品关系';

-- ------------------------------------------------------------
-- 10.3.5 订单明细 / 10.4 用户端
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL,
  `number` varchar(50) DEFAULT NULL COMMENT '订单号',
  `status` int NOT NULL DEFAULT '1' COMMENT '订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `address_book_id` bigint NOT NULL COMMENT '地址id',
  `order_time` datetime NOT NULL COMMENT '下单时间',
  `checkout_time` datetime DEFAULT NULL COMMENT '结账时间',
  `pay_method` int NOT NULL DEFAULT '1' COMMENT '支付方式 1微信 2支付宝',
  `amount` decimal(10,2) NOT NULL COMMENT '实收金额',
  `remark` varchar(100) DEFAULT NULL COMMENT '备注',
  `phone` varchar(11) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `user_name` varchar(32) DEFAULT NULL,
  `consignee` varchar(32) DEFAULT NULL,
  `cancel_reason` varchar(255) DEFAULT NULL,
  `rejection_reason` varchar(255) DEFAULT NULL,
  `cancel_time` datetime DEFAULT NULL,
  `estimated_delivery_time` datetime DEFAULT NULL,
  `delivery_status` int DEFAULT '1' COMMENT '配送状态 1立即送出 0选择具体时间',
  `delivery_time` datetime DEFAULT NULL,
  `pack_amount` int DEFAULT NULL COMMENT '打包费',
  `tableware_number` int DEFAULT NULL,
  `tableware_status` int DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单';

DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `id` bigint NOT NULL,
  `name` varchar(32) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `order_id` bigint NOT NULL,
  `dish_id` bigint DEFAULT NULL,
  `setmeal_id` bigint DEFAULT NULL,
  `dish_flavor` varchar(50) DEFAULT NULL,
  `number` int NOT NULL DEFAULT '1',
  `amount` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL,
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `sex` varchar(2) DEFAULT NULL,
  `id_number` varchar(18) DEFAULT NULL,
  `avatar` varchar(500) DEFAULT NULL,
  `status` int DEFAULT '1',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息';

DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
  `id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `consignee` varchar(50) NOT NULL COMMENT '收货人',
  `sex` varchar(2) DEFAULT NULL,
  `phone` varchar(11) NOT NULL,
  `province_code` varchar(12) DEFAULT NULL,
  `province_name` varchar(32) DEFAULT NULL,
  `city_code` varchar(12) DEFAULT NULL,
  `city_name` varchar(32) DEFAULT NULL,
  `district_code` varchar(12) DEFAULT NULL,
  `district_name` varchar(32) DEFAULT NULL,
  `detail` varchar(200) DEFAULT NULL COMMENT '详细地址',
  `label` varchar(100) DEFAULT NULL COMMENT '标签',
  `is_default` int DEFAULT '0' COMMENT '默认地址 1是 0否',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `is_deleted` int DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地址簿';

DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
  `id` bigint NOT NULL,
  `name` varchar(32) DEFAULT NULL COMMENT '商品名称',
  `image` varchar(255) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `dish_id` bigint DEFAULT NULL,
  `setmeal_id` bigint DEFAULT NULL,
  `dish_flavor` varchar(50) DEFAULT NULL,
  `number` int NOT NULL DEFAULT '1',
  `amount` decimal(10,2) NOT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

-- ------------------------------------------------------------
-- 演示数据（菜品 / 口味 / 套餐 / 订单 / 用户 / 地址）
-- ------------------------------------------------------------
INSERT INTO `dish` (`id`,`name`,`category_id`,`price`,`image`,`description`,`status`,`sort`,`create_time`,`update_time`,`create_user`,`update_user`,`is_deleted`) VALUES
  (101, '水煮鱼', 1397844339607359490, 58.00, NULL, '麻辣鲜香，选用新鲜草鱼', 1, 10, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0),
  (102, '毛血旺', 1397844339607359490, 46.00, NULL, '重庆风味，麻辣过瘾', 1, 20, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0),
  (103, '扬州炒饭', 1397844303408574465, 22.00, NULL, '粒粒分明，配料丰富', 1, 30, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0),
  (104, '手工水饺', 1397844303408574465, 18.00, NULL, '现包现煮，皮薄馅大', 0, 40, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0),
  (105, '柠檬茶', 1397844263642378242, 9.90, NULL, '解腻首选', 1, 50, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);

INSERT INTO `dish_flavor` (`id`,`dish_id`,`name`,`value`) VALUES
  (201, 101, '辣度', '["不辣","微辣","中辣","重辣"]'),
  (202, 101, '忌口', '["不要葱","不要姜","不要蒜"]'),
  (203, 102, '辣度', '["微辣","中辣","重辣"]');

INSERT INTO `setmeal` (`id`,`category_id`,`name`,`price`,`status`,`code`,`description`,`image`,`sort`,`create_time`,`update_time`,`create_user`,`update_user`,`is_deleted`) VALUES
  (301, 1397844355637895169, '双人商务套餐', 88.00, 1, 'SW001', '两荤一素，适合两人午餐', NULL, 10, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0),
  (302, 1397844370818252802, '人气单人餐', 36.00, 1, 'RQ001', '招牌组合，回头客首选', NULL, 20, '2026-11-24 10:00:00','2026-11-24 10:00:00',1,1,0);

INSERT INTO `setmeal_dish` (`id`,`setmeal_id`,`dish_id`,`name`,`price`,`copies`) VALUES
  (401, 301, 101, '水煮鱼', 58.00, 1),
  (402, 301, 103, '扬州炒饭', 22.00, 2),
  (403, 302, 102, '毛血旺', 46.00, 1),
  (404, 302, 105, '柠檬茶', 9.90, 1);

INSERT INTO `user` (`id`,`name`,`phone`,`sex`,`id_number`,`avatar`,`status`,`create_time`,`update_time`) VALUES
  (501, '测试用户', '13800138000', '1', NULL, NULL, 1, '2026-11-24 10:00:00', '2026-11-24 10:00:00');

INSERT INTO `address_book` (`id`,`user_id`,`consignee`,`sex`,`phone`,`province_code`,`province_name`,`city_code`,`city_name`,`district_code`,`district_name`,`detail`,`label`,`is_default`,`create_time`,`update_time`,`is_deleted`) VALUES
  (601, 501, '张三', '1', '13800138000', '440000', '广东省', '440300', '深圳市', '440305', '南山区', '科技园路 1 号 3 栋 501', '公司', 1, '2026-11-24 10:00:00', '2026-11-24 10:00:00', 0);

INSERT INTO `orders` (`id`,`number`,`status`,`user_id`,`address_book_id`,`order_time`,`checkout_time`,`pay_method`,`amount`,`remark`,`phone`,`address`,`user_name`,`consignee`,`delivery_status`,`pack_amount`,`tableware_number`,`tableware_status`) VALUES
  (701, '202611240001', 5, 501, 601, '2026-11-24 11:20:00', '2026-11-24 11:21:00', 1, 104.00, '不要辣', '13800138000', '广东省深圳市南山区科技园路 1 号 3 栋 501', '测试用户', '张三', 1, 2, 2, 1),
  (702, '202611240002', 2, 501, 601, '2026-11-24 12:05:00', NULL, 1, 36.00, '', '13800138000', '广东省深圳市南山区科技园路 1 号 3 栋 501', '测试用户', '张三', 1, 2, 1, 1);

INSERT INTO `order_detail` (`id`,`name`,`image`,`order_id`,`dish_id`,`setmeal_id`,`dish_flavor`,`number`,`amount`) VALUES
  (801, '水煮鱼', NULL, 701, 101, NULL, '微辣', 1, 58.00),
  (802, '扬州炒饭', NULL, 701, 103, NULL, NULL, 2, 44.00),
  (803, '人气单人餐', NULL, 702, NULL, 302, NULL, 1, 36.00);


