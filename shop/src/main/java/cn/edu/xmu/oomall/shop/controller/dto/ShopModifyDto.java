package cn.edu.xmu.oomall.shop.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 */
@NoArgsConstructor
@Data
public class ShopModifyDto {
    /**
     * 联系人信息
     */
    ShopConsigneeDto consigneeInfo;

    /**
     * 商铺免邮金额
     */
    Integer freeThreshold;
}
