/*
 Navicat Premium Data Transfer

 Source Server         : root
 Source Server Type    : MySQL
 Source Server Version : 80404 (8.4.4)
 Source Host           : localhost:3306
 Source Schema         : oomall

 Target Server Type    : MySQL
 Target Server Version : 80404 (8.4.4)
 File Encoding         : 65001

 Date: 20/12/2025 19:18:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for aftersale_order
-- ----------------------------
DROP TABLE IF EXISTS `aftersale_order`;
CREATE TABLE `aftersale_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type` tinyint NOT NULL COMMENT '类型：0仅退款 1退货退款 2服务',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地址',
  `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `serial_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '串号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_item_id` int NOT NULL COMMENT '订单明细ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0未审核 1已审核 2待寄回验收 3服务商接受 5已完成',
  `apply_refund_amount` bigint NULL DEFAULT NULL COMMENT '申请退款金额(分)',
  `time` datetime NOT NULL COMMENT '申请时间',
  `result` tinyint NULL DEFAULT NULL COMMENT '审核结果：0通过 1不通过',
  `reason_customer` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '顾客售后原因',
  `reason_shop` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商家审核结论',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `service_order_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务单ID',
  `express_id` bigint NULL DEFAULT NULL COMMENT '快递信息ID',
  `confirm_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `confirmed_by` bigint NULL DEFAULT NULL COMMENT '审核人',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of aftersale_order
-- ----------------------------
INSERT INTO `aftersale_order` VALUES (1, 0, 1, '北京市海淀区中关村大街1号', '张三', '13800138001', 'SN202512180001', 10001, 1, 0, 19900, '2025-12-18 09:30:00', NULL, '商品质量有问题', NULL, 1001, 'SO20251218002', NULL, '2025-12-19 09:47:27', NULL);
INSERT INTO `aftersale_order` VALUES (2, 1, 2, '上海市浦东新区陆家嘴环路100号', '李四', '13900139002', 'SN202512180002', 10002, 2, 0, 39800, '2025-12-18 10:15:00', 0, '收到商品与描述不符', '情况属实，同意退货退款', 1001, 'SO20251218003', 20001, '2025-12-18 14:20:00', 10001);
INSERT INTO `aftersale_order` VALUES (3, 1, 1, '广州市天河区体育西路101号', '王五', '13600136003', 'SN202512180003', 10003, 3, 2, 5990, '2025-12-18 11:00:00', 0, '尺码不合适', '同意退货，请尽快寄回', 1002, 'SO20251218004', 20002, '2025-12-18 15:30:00', 10002);
INSERT INTO `aftersale_order` VALUES (4, 2, 1, '深圳市南山区科技园科技中二路', '赵六', '13500135004', 'SN202512180004', 10004, 4, 1, NULL, '2025-12-18 13:45:00', 1, '需要维修服务', '已过保修期，无法提供免费维修', 1001, 'SO20251218005', NULL, '2025-12-18 16:10:00', 10003);
INSERT INTO `aftersale_order` VALUES (5, 0, 1, '杭州市西湖区文三路398号', '孙七', '13700137005', 'SN202512180005', 10005, 5, 5, 29900, '2025-12-18 08:20:00', 0, '商品损坏', '审核通过，已退款', 1003, 'SO20251218006', NULL, '2025-12-18 11:45:00', 10004);
INSERT INTO `aftersale_order` VALUES (6, 2, 1, '南京市鼓楼区中山路1号', '周八', '13100131006', 'SN202512180006', 10006, 6, 3, NULL, '2025-12-18 14:00:00', 0, '安装服务', '已安排服务商上门', 1002, 'SO20251218007', NULL, '2025-12-18 17:30:00', 10005);
INSERT INTO `aftersale_order` VALUES (7, 1, 3, '武汉市武昌区中南路1号', '吴九', '13200132007', 'SN202512180007', 10007, 7, 0, 89700, '2025-12-18 16:40:00', NULL, '商品颜色错误', NULL, 1003, 'SO20251218008', NULL, NULL, NULL);
INSERT INTO `aftersale_order` VALUES (8, 0, 1, '成都市锦江区总府路1号', '郑十', '13300133008', 'SN202512180008', 10008, 8, 1, 14900, '2025-12-18 09:10:00', 0, '价格保护申请', '符合价保规则，同意退款', 1001, 'SO20251218009', NULL, '2025-12-18 13:20:00', 10006);
INSERT INTO `aftersale_order` VALUES (9, 2, 1, '重庆市渝中区解放碑步行街', '钱一', '13400134009', 'SN202512180009', 10009, 9, 0, NULL, '2025-12-18 15:30:00', NULL, '延保服务咨询', NULL, 1002, 'SO202512180010', NULL, NULL, NULL);
INSERT INTO `aftersale_order` VALUES (10, 1, 2, '西安市雁塔区长安中路1号', '冯二', '13000130010', 'SN202512180010', 10010, 10, 2, 9980, '2025-12-18 11:45:00', 0, '商品包装破损', '同意退货，请保持商品完好', 1003, 'SO20251218001', 20003, '2025-12-18 18:00:00', 10007);

-- ----------------------------
-- Table structure for orderitem
-- ----------------------------
DROP TABLE IF EXISTS `orderitem`;
CREATE TABLE `orderitem`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `product_id` bigint NULL DEFAULT NULL COMMENT '商品编号',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '商铺编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orderitem
-- ----------------------------

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '商铺编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product
-- ----------------------------

-- ----------------------------
-- Table structure for service
-- ----------------------------
DROP TABLE IF EXISTS `service`;
CREATE TABLE `service`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务描述',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '商铺编号',
  `product_id` bigint NULL DEFAULT NULL COMMENT '商品编号',
  `status` tinyint NOT NULL COMMENT '0有效 1停修 2删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service
-- ----------------------------

-- ----------------------------
-- Table structure for service_contract
-- ----------------------------
DROP TABLE IF EXISTS `service_contract`;
CREATE TABLE `service_contract`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `service_provider_id` bigint NULL DEFAULT NULL COMMENT '服务商编号',
  `service_id` bigint NULL DEFAULT NULL COMMENT '服务编号',
  `region_id` bigint NULL DEFAULT NULL COMMENT '地区编号',
  `begtime` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `endtime` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `shop_id` bigint NULL DEFAULT NULL COMMENT '商铺编号',
  `product_id` bigint NULL DEFAULT NULL COMMENT '商品编号',
  `status` tinyint NOT NULL COMMENT '0正常 1暂停',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_contract
-- ----------------------------

-- ----------------------------
-- Table structure for service_order
-- ----------------------------
DROP TABLE IF EXISTS `service_order`;
CREATE TABLE `service_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `service_sn` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务单号',
  `type` tinyint NOT NULL COMMENT '0上门 1寄件 2线下',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务地址',
  `consignee` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `mobile` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `status` tinyint NOT NULL COMMENT '0有效 1停修 2结束',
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
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_order
-- ----------------------------

-- ----------------------------
-- Table structure for service_provider
-- ----------------------------
DROP TABLE IF EXISTS `service_provider`;
CREATE TABLE `service_provider`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '服务商名称',
  `consignee` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '服务商地址',
  `mobile` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `status` tinyint NOT NULL COMMENT '0正常 1暂停 2封禁',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_provider
-- ----------------------------

-- ----------------------------
-- Table structure for service_staff
-- ----------------------------
DROP TABLE IF EXISTS `service_staff`;
CREATE TABLE `service_staff`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `service_provider_id` bigint NOT NULL COMMENT '服务商编号',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '姓名',
  `mobile` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '电话',
  `status` tinyint NOT NULL COMMENT '0正常 1暂停 2封禁',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `service_provider_id`(`service_provider_id` ASC) USING BTREE,
  CONSTRAINT `service_staff_ibfk_1` FOREIGN KEY (`service_provider_id`) REFERENCES `service_provider` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_staff
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
