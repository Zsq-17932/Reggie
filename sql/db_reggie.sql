-- ============================================================
-- 瑞吉外卖 数据库脚本（reggie）
-- 说明：字符集 utf8mb4，主键为 bigint 且由 MyBatis-Plus 雪花算法生成（不使用自增）
-- 账号：admin / 123456（password 字段存的是 123456 的 MD5）
-- ============================================================

CREATE DATABASE IF NOT EXISTS `reggie` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `reggie`;

-- ----------------------------
-- 1、员工表
-- ----------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
  `id`          bigint       NOT NULL COMMENT '主键',
  `name`        varchar(32)  NOT NULL COMMENT '姓名',
  `username`    varchar(32)  NOT NULL COMMENT '账号',
  `password`    varchar(64)  NOT NULL COMMENT '密码',
  `phone`       varchar(11)  NOT NULL COMMENT '手机号',
  `sex`         char(2)      NOT NULL COMMENT '性别',
  `id_number`   varchar(18)  NOT NULL COMMENT '身份证号',
  `status`      int          NOT NULL DEFAULT '1' COMMENT '状态 0:禁用，1:启用',
  `token_version` int        NOT NULL DEFAULT '0' COMMENT '令牌版本号，改密码时+1使旧会话失效',
  `create_time` datetime     DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime     DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint       DEFAULT NULL COMMENT '创建人',
  `update_user` bigint       DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工信息';

-- ----------------------------
-- 2、分类表（菜品分类 / 套餐分类）
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id`          bigint      NOT NULL COMMENT '主键',
  `type`        int         DEFAULT NULL COMMENT '类型 1 菜品分类 2 套餐分类',
  `name`        varchar(64) NOT NULL COMMENT '分类名称',
  `sort`        int         NOT NULL DEFAULT '0' COMMENT '顺序',
  `create_time` datetime    DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime    DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint      DEFAULT NULL COMMENT '创建人',
  `update_user` bigint      DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品及套餐分类';

-- ----------------------------
-- 3、菜品表
-- ----------------------------
DROP TABLE IF EXISTS `dish`;
CREATE TABLE `dish` (
  `id`          bigint        NOT NULL COMMENT '主键',
  `name`        varchar(64)   NOT NULL COMMENT '菜品名称',
  `category_id` bigint        NOT NULL COMMENT '菜品分类id',
  `price`       decimal(10,2) DEFAULT NULL COMMENT '菜品价格',
  `code`        varchar(64)   NOT NULL DEFAULT '' COMMENT '商品码',
  `image`       varchar(200)  NOT NULL COMMENT '图片',
  `description` varchar(400)  DEFAULT NULL COMMENT '描述信息',
  `status`      int           NOT NULL DEFAULT '1' COMMENT '0 停售 1 起售',
  `sort`        int           NOT NULL DEFAULT '0' COMMENT '顺序',
  `create_time` datetime      DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime      DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint        DEFAULT NULL COMMENT '创建人',
  `update_user` bigint        DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_dish_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品';

-- ----------------------------
-- 4、菜品口味表
-- ----------------------------
DROP TABLE IF EXISTS `dish_flavor`;
CREATE TABLE `dish_flavor` (
  `id`          bigint       NOT NULL COMMENT '主键',
  `dish_id`     bigint       NOT NULL COMMENT '菜品',
  `name`        varchar(64)  DEFAULT NULL COMMENT '口味名称',
  `value`       varchar(500) DEFAULT NULL COMMENT '口味数据list',
  `create_time` datetime     DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime     DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint       DEFAULT NULL COMMENT '创建人',
  `update_user` bigint       DEFAULT NULL COMMENT '修改人',
  `is_deleted`  int          NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品口味关系表';

-- ----------------------------
-- 5、套餐表
-- ----------------------------
DROP TABLE IF EXISTS `setmeal`;
CREATE TABLE `setmeal` (
  `id`          bigint        NOT NULL COMMENT '主键',
  `category_id` bigint        NOT NULL COMMENT '套餐分类',
  `name`        varchar(64)   NOT NULL COMMENT '套餐名称',
  `price`       decimal(10,2) NOT NULL COMMENT '套餐价',
  `status`      int           DEFAULT '1' COMMENT '售卖状态 0:停售 1:起售',
  `code`        varchar(64)   NOT NULL COMMENT '编码',
  `description` varchar(255)  DEFAULT NULL COMMENT '描述',
  `image`       varchar(200)  NOT NULL COMMENT '图片',
  `create_time` datetime      DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime      DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint        DEFAULT NULL COMMENT '创建人',
  `update_user` bigint        DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_setmeal_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐';

-- ----------------------------
-- 6、套餐菜品关系表
-- ----------------------------
DROP TABLE IF EXISTS `setmeal_dish`;
CREATE TABLE `setmeal_dish` (
  `id`         bigint        NOT NULL COMMENT '主键',
  `setmeal_id` bigint        DEFAULT NULL COMMENT '套餐id',
  `dish_id`    bigint        DEFAULT NULL COMMENT '菜品id',
  `name`       varchar(32)   DEFAULT NULL COMMENT '菜品名称 （冗余字段）',
  `price`      decimal(10,2) DEFAULT NULL COMMENT '菜品原价（冗余字段）',
  `copies`     int           DEFAULT NULL COMMENT '份数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐菜品关系';

-- ----------------------------
-- 7、用户表（C 端顾客）
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`          bigint       NOT NULL COMMENT '主键',
  `name`        varchar(50)  DEFAULT NULL COMMENT '姓名',
  `phone`       varchar(11)  NOT NULL COMMENT '手机号',
  `sex`         varchar(2)   DEFAULT NULL COMMENT '性别',
  `id_number`   varchar(18)  DEFAULT NULL COMMENT '身份证号',
  `avatar`      varchar(500) DEFAULT NULL COMMENT '头像',
  `status`      int          NOT NULL DEFAULT '1' COMMENT '状态 0:禁用，1:正常',
  `create_time` datetime     DEFAULT NULL,
  `update_time` datetime     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息';

-- ----------------------------
-- 8、地址簿表
-- ----------------------------
DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
  `id`            bigint       NOT NULL COMMENT '主键',
  `user_id`       bigint       NOT NULL COMMENT '用户id',
  `consignee`     varchar(50)  NOT NULL COMMENT '收货人',
  `sex`           varchar(2)   DEFAULT NULL COMMENT '性别',
  `phone`         varchar(11)  NOT NULL COMMENT '手机号',
  `province_code` varchar(12)  DEFAULT NULL COMMENT '省级区划编号',
  `province_name` varchar(32)  DEFAULT NULL COMMENT '省级名称',
  `city_code`     varchar(12)  DEFAULT NULL COMMENT '市级区划编号',
  `city_name`     varchar(32)  DEFAULT NULL COMMENT '市级名称',
  `district_code` varchar(12)  DEFAULT NULL COMMENT '区级区划编号',
  `district_name` varchar(32)  DEFAULT NULL COMMENT '区级名称',
  `detail`        varchar(200) DEFAULT NULL COMMENT '详细地址',
  `label`         varchar(100) DEFAULT NULL COMMENT '标签',
  `is_default`    tinyint(1)   NOT NULL DEFAULT '0' COMMENT '默认地址 0 否 1 是',
  `create_time`   datetime     DEFAULT NULL,
  `update_time`   datetime     DEFAULT NULL,
  `create_user`   bigint       DEFAULT NULL,
  `update_user`   bigint       DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地址簿';

-- ----------------------------
-- 9、购物车表
-- ----------------------------
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
  `id`          bigint        NOT NULL COMMENT '主键',
  `name`        varchar(50)   DEFAULT NULL COMMENT '商品名称',
  `image`       varchar(200)  DEFAULT NULL COMMENT '图片',
  `user_id`     bigint        NOT NULL COMMENT '所属用户',
  `dish_id`     bigint        DEFAULT NULL COMMENT '菜品id',
  `setmeal_id`  bigint        DEFAULT NULL COMMENT '套餐id',
  `dish_flavor` varchar(50)   DEFAULT NULL COMMENT '口味',
  `number`      int           NOT NULL DEFAULT '1' COMMENT '数量',
  `amount`      decimal(10,2) NOT NULL COMMENT '金额',
  `create_time` datetime      DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

-- ----------------------------
-- 10、订单表
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id`                      bigint        NOT NULL COMMENT '主键',
  `number`                  varchar(50)   DEFAULT NULL COMMENT '订单号',
  `status`                  int           NOT NULL DEFAULT '1' COMMENT '订单状态 1待付款 2待派送 3已派送 4已完成 5已取消',
  `user_id`                 bigint        NOT NULL COMMENT '下单用户',
  `address_book_id`         bigint        NOT NULL COMMENT '地址id',
  `order_time`              datetime      NOT NULL COMMENT '下单时间',
  `checkout_time`           datetime      DEFAULT NULL COMMENT '结账时间',
  `pay_method`              int           NOT NULL DEFAULT '1' COMMENT '支付方式 1微信 2支付宝',
  `pay_status`              tinyint       NOT NULL DEFAULT '0' COMMENT '支付状态 0未支付 1已支付',
  `amount`                  decimal(10,2) NOT NULL COMMENT '实收金额',
  `remark`                  varchar(100)  DEFAULT NULL COMMENT '备注',
  `phone`                   varchar(11)   DEFAULT NULL COMMENT '手机号',
  `address`                 varchar(255)  DEFAULT NULL COMMENT '地址',
  `user_name`               varchar(32)   DEFAULT NULL COMMENT '用户名',
  `consignee`               varchar(32)   DEFAULT NULL COMMENT '收货人',
  `cancel_reason`           varchar(255)  DEFAULT NULL COMMENT '订单取消原因',
  `rejection_reason`        varchar(255)  DEFAULT NULL COMMENT '订单拒绝原因',
  `cancel_time`             datetime      DEFAULT NULL COMMENT '订单取消时间',
  `estimated_delivery_time` datetime      DEFAULT NULL COMMENT '预计送达时间',
  `delivery_status`         tinyint       NOT NULL DEFAULT '1' COMMENT '配送状态 1立即送出 0选择具体时间',
  `delivery_time`           datetime      DEFAULT NULL COMMENT '送达时间',
  `pack_amount`             int           DEFAULT NULL COMMENT '打包费',
  `tableware_number`        int           DEFAULT NULL COMMENT '餐具数量',
  `tableware_status`        tinyint       NOT NULL DEFAULT '0' COMMENT '餐具数量状态 1按餐量提供 0选择具体数量',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单';

-- ----------------------------
-- 11、订单明细表
-- ----------------------------
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `id`          bigint        NOT NULL COMMENT '主键',
  `name`        varchar(50)   DEFAULT NULL COMMENT '名字',
  `image`       varchar(200)  DEFAULT NULL COMMENT '图片',
  `order_id`    bigint        NOT NULL COMMENT '订单id',
  `dish_id`     bigint        DEFAULT NULL COMMENT '菜品id',
  `setmeal_id`  bigint        DEFAULT NULL COMMENT '套餐id',
  `dish_flavor` varchar(50)   DEFAULT NULL COMMENT '口味',
  `number`      int           NOT NULL DEFAULT '1' COMMENT '数量',
  `amount`      decimal(10,2) NOT NULL COMMENT '金额',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 员工：admin / 123456
INSERT INTO `employee` (`id`, `name`, `username`, `password`, `phone`, `sex`, `id_number`, `status`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
(1, '管理员', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '13812312312', '1', '110101199001011234', 1, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1);

-- 分类
INSERT INTO `category` (`id`, `type`, `name`, `sort`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
(11, 1, '湘菜', 1, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(12, 1, '粤菜', 2, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(13, 1, '川菜', 3, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(21, 2, '超值周末套餐', 1, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(22, 2, '儿童套餐', 2, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1);

-- 菜品
INSERT INTO `dish` (`id`, `name`, `category_id`, `price`, `code`, `image`, `description`, `status`, `sort`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
(101, '开水白菜', 11, 42.00, '000001', 'koushuibaicai.jpg', '开水白菜', 1, 1, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(102, '剁椒鱼头', 11, 68.00, '000002', 'duojiaoyutou.jpg', '湘菜招牌，鲜辣开胃', 1, 2, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(103, '老火靓汤', 12, 38.00, '000003', 'laohuoliangtang.jpg', '广式老火靓汤', 1, 3, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(104, '白切鸡', 12, 58.00, '000004', 'baiqieji.jpg', '粤菜经典', 1, 4, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(105, '麻婆豆腐', 13, 22.00, '000005', 'mapodoufu.jpg', '川菜下饭神器', 1, 5, '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1);

-- 菜品口味
INSERT INTO `dish_flavor` (`id`, `dish_id`, `name`, `value`) VALUES
(1001, 101, '甜味', '["无糖","少糖","半糖","多糖"]'),
(1002, 102, '辣度', '["不辣","微辣","中辣","重辣"]'),
(1003, 103, '温度', '["常温","温","热"]'),
(1004, 105, '辣度', '["不辣","微辣","中辣","重辣"]');

-- 套餐
INSERT INTO `setmeal` (`id`, `category_id`, `name`, `price`, `status`, `code`, `description`, `image`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
(201, 21, '工作日超值A餐', 98.00, 1, '100001', '湘菜双人套餐', 'gongzuorichaozhia.jpg', '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1),
(202, 22, '儿童套餐A计划', 45.00, 1, '100002', '适合小朋友的营养套餐', 'ertongtaocana.jpg', '2021-10-27 09:00:00', '2021-10-27 09:00:00', 1, 1);

-- 套餐菜品关系
INSERT INTO `setmeal_dish` (`id`, `setmeal_id`, `dish_id`, `name`, `price`, `copies`) VALUES
(3001, 201, 101, '开水白菜', 42.00, 1),
(3002, 201, 102, '剁椒鱼头', 68.00, 1),
(3003, 202, 103, '老火靓汤', 38.00, 1),
(3004, 202, 105, '麻婆豆腐', 22.00, 1);
