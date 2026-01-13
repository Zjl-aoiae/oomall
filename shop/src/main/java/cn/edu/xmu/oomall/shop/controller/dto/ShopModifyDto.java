package cn.edu.xmu.oomall.shop.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 店家修改店铺信息请求体
 */
@NoArgsConstructor
@Data
public class ShopModifyDto {
    /**
     * 联系人姓名
     */
    String consignee;

    /**
     * 联系电话
     */
    String mobile;

    /**
     * 联系地址
     */
    String address;

    /**
     * 地区id
     */
    Long regionId;

    /**
     * 商铺免邮金额
     */
    Integer freeThreshold;
}
