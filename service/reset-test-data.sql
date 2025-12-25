-- 重置测试数据SQL脚本
-- 用于重新准备测试数据（清理已取消的状态）

-- 设置客户端字符集，防止中文乱码
SET NAMES utf8mb4;

USE service;

-- 删除所有测试数据（根据service_sn匹配，更安全，避免ID问题）
DELETE FROM service_order WHERE service_sn LIKE 'SO20251221%';

-- 删除所有其他测试数据（如果有的话，确保表是干净的）
-- 注意：如果表中有生产数据，请注释掉下面这行
DELETE FROM service_order;

-- 重置自增ID（必须在删除后、插入前执行）
-- 注意：删除所有数据后，AUTO_INCREMENT才能重置为1
ALTER TABLE service_order AUTO_INCREMENT = 1;

-- 重新插入测试数据
-- 测试数据1：尚未有服务商接单（status=0, service_provider_id=NULL）
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址1', '张三', '13800138001',
    0, '测试服务单1-尚未有服务商接单', NULL, 1
);

-- 测试数据2：已有服务商接单但还没开始服务（status=1）
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址2', '李四', '13800138002',
    1, '测试服务单2-已接单未开始', 1, 1
);

-- 测试数据3：已有服务商接单并已经开始服务（status=2）
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址3', '王五', '13800138003',
    2, '测试服务单3-进行中', 1, 1
);

-- 测试数据4：已完成（status=4）- 用于测试不允许取消的场景
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址4', '赵六', '13800138004',
    4, '测试服务单4-已完成', 1, 1
);

-- 测试数据5：寄件服务（type=1）- 用于测试寄件服务的取消
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 1, '北京市朝阳区测试地址5', '钱七', '13800138005',
    1, '测试服务单5-寄件服务已接单', 1, 1
);

-- 测试数据6：尚未有服务商接单（status=0）- 取消"尚未有服务商接单"
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址6', '孙八', '13800138006',
    0, '测试服务单6-尚未有服务商接单', NULL, 1
);

-- 测试数据7：暂停的上门服务（status=3, type=0）- 取消"暂停中"的上门服务
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址7', '周九', '13800138007',
    3, '测试服务单7-暂停的上门服务', 1, 1
);

-- 测试数据8：已取消（status=5）- 取消"已取消"的服务单
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 0, '北京市朝阳区测试地址8', '吴十', '13800138008',
    5, '测试服务单8-已取消', 1, 1
);

-- 测试数据9：暂停的寄件服务（status=3, type=1）- 取消"暂停中"的寄件服务
INSERT INTO service_order (
    service_sn, type, address, consignee, mobile,
    status, description, service_provider_id, shop_id
) VALUES (
    NULL, 1, '北京市朝阳区测试地址9', '郑十一', '13800138009',
    3, '测试服务单9-暂停的寄件服务', 1, 1
);

-- 查看插入的数据
SELECT 
    id,
    mobile,
    type,
    CASE type 
        WHEN 0 THEN '上门'
        WHEN 1 THEN '寄件'
        WHEN 2 THEN '线下'
    END AS type_name,
    status,
    CASE status
        WHEN 0 THEN '尚未有服务商接单'
        WHEN 1 THEN '已有服务商接单但还没开始服务'
        WHEN 2 THEN '已有服务商接单并已经开始服务'
        WHEN 3 THEN '暂停'
        WHEN 4 THEN '已完成'
        WHEN 5 THEN '已取消'
    END AS status_name,
    service_provider_id,
    description
FROM service_order 
WHERE mobile LIKE '1380013800%'
ORDER BY id;

