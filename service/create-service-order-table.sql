-- 创建service_order表的SQL脚本
-- 用于service模块

USE service;

DROP TABLE IF EXISTS `service_order`;
CREATE TABLE `service_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `service_sn` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务单号',
  `type` tinyint NOT NULL COMMENT '0上门 1寄件 2线下',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务地址',
  `consignee` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `mobile` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `status` tinyint NOT NULL COMMENT '0尚未有服务商接单 1已有服务商接单但还没开始服务 2已有服务商接单并已经开始服务 3暂停 4已完成 5已取消',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务描述',
  `service_time` datetime NULL DEFAULT NULL COMMENT '服务时间',
  `result` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务结果',
  `serial_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务对应的商品串号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '商铺编号',
  `service_provider_id` bigint NULL DEFAULT NULL COMMENT '服务商编号',
  `service_contract_id` bigint NULL DEFAULT NULL COMMENT '服务合同编号',
  `service_staff_id` bigint NULL DEFAULT NULL COMMENT '服务人员编号',
  `product_id` bigint NULL DEFAULT NULL COMMENT '商品编号',
  `customer_id` bigint NULL DEFAULT NULL COMMENT '顾客编号',
  `express_id` bigint NULL DEFAULT NULL COMMENT '运单号',
  `service_id` bigint NULL DEFAULT NULL COMMENT '服务编号',
  `orderitem_id` bigint NULL DEFAULT NULL COMMENT '订单明细编号',
  `order_id` bigint NULL DEFAULT NULL COMMENT '订单编号',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_shop_id`(`shop_id` ASC) USING BTREE,
  INDEX `idx_service_provider_id`(`service_provider_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '服务单表' ROW_FORMAT = Dynamic;

