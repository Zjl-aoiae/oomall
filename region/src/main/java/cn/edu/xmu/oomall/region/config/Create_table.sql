-- 1. 切换到正确的数据库 (关键修复)
/**
 * @author 刘建超 19720232202772
 * Modified at 2025-12-08
 */
USE oomall_demo;

-- 2. 建表结构
DROP TABLE IF EXISTS `region_region`;

CREATE TABLE `region_region` (
                                 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                                 `pid` bigint DEFAULT NULL COMMENT '父ID (0为顶级)',
                                 `level` tinyint DEFAULT NULL COMMENT '层级',
                                 `name` varchar(255) DEFAULT NULL COMMENT '地区名称',
                                 `short_name` varchar(255) DEFAULT NULL COMMENT '简称',
                                 `merger_name` varchar(255) DEFAULT NULL COMMENT '全称组合',
                                 `pinyin` varchar(255) DEFAULT NULL COMMENT '拼音',
                                 `area_code` varchar(50) DEFAULT NULL COMMENT '地区码',
                                 `zip_code` varchar(50) DEFAULT NULL COMMENT '邮政编码',
                                 `city_code` varchar(50) DEFAULT NULL COMMENT '电话区号',
                                 `lng` decimal(10,6) DEFAULT NULL COMMENT '经度',
                                 `lat` decimal(10,6) DEFAULT NULL COMMENT '纬度',
                                 `status` tinyint DEFAULT '0' COMMENT '状态: 0有效, 1停用, 2废弃',
                                 `creator` varchar(64) DEFAULT NULL COMMENT '创建者',
                                 `modifier` varchar(64) DEFAULT NULL COMMENT '修改者',
                                 `gmt_create` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 `gmt_modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
                                 PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地区表';

-- 3. 清空旧数据（防止主键冲突）
TRUNCATE TABLE `region_region`;

-- 4. 插入测试数据

-- 基础层级结构 (1:北京 -> 2:直辖区 -> 3:东城区 -> 4:东华门)
INSERT INTO `region_region` (`id`, `pid`, `level`, `name`, `short_name`, `merger_name`, `pinyin`, `lng`, `lat`, `status`, `area_code`, `zip_code`, `city_code`) VALUES
                                                                                                                                                                    (1, 0, 1, '北京市', '北京', '中国,北京', 'BeiJing', 116.407526, 39.904030, 0, '110000', '100000', '010'),
                                                                                                                                                                    (2, 1, 2, '直辖区', '直辖区', '中国,北京,直辖区', 'ZhiXiaQu', 116.407526, 39.904030, 0, '110100', '100000', '010'),
                                                                                                                                                                    (3, 2, 3, '东城区', '东城', '中国,北京,东城', 'DongCheng', 116.416357, 39.928353, 0, '110101', '100010', '010'),
                                                                                                                                                                    (4, 3, 4, '东华门街道办事处', '东华门', '北京,东城,东华门', 'DongHuaMen', 116.406708, 39.914219, 0, '110101001', '100006', '010');

-- ID 4 的子地区 (ID 5-15, 状态有效)
INSERT INTO `region_region` (`id`, `pid`, `level`, `name`, `status`) VALUES
                                                                         (5, 4, 5, '多福巷社区居委会', 0),
                                                                         (6, 4, 5, '银闸社区居委会', 0),
                                                                         (7, 4, 5, '东厂社区居委会', 0),
                                                                         (8, 4, 5, '智德社区居委会', 0),
                                                                         (9, 4, 5, '南池子社区居委会', 0),
                                                                         (10, 4, 5, '黄图岗社区居委会', 0),
                                                                         (11, 4, 5, '灯市口社区居委会', 0),
                                                                         (12, 4, 5, '正义路社区居委会', 0),
                                                                         (13, 4, 5, '甘雨社区居委会', 0),
                                                                         (14, 4, 5, '台基厂社区居委会', 0),
                                                                         (15, 4, 5, '韶九社区居委会', 0);

-- 特殊状态测试用例
-- ID 16: 状态停用(1)
INSERT INTO `region_region` (`id`, `pid`, `level`, `name`, `status`) VALUES
    (16, 4, 5, '王府井社区居委会', 1);

-- ID 819: 状态废弃(2)
INSERT INTO `region_region` (`id`, `pid`, `level`, `name`, `status`) VALUES
    (819, 3, 4, '废弃测试区', 2);

-- ID 801, 802: 父级停用场景
INSERT INTO `region_region` (`id`, `pid`, `level`, `name`, `status`) VALUES
    (801, 3, 4, '父级停用区', 1);

INSERT INTO `region_region` (`id`, `pid`, `level`, `name`, `status`) VALUES
    (802, 801, 5, '子级待恢复区', 1);