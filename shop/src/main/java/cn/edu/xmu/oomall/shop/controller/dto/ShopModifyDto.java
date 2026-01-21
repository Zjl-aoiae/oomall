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
    private String consignee;

    /**
     * 联系电话
     */
    private String mobile;

    /**
     * 联系地址
     */
    private String address;

    /**
     * 地区id
     */
    private Long regionId;

    /**
     * 商铺免邮金额
     */
    private Integer freeThreshold;
}
