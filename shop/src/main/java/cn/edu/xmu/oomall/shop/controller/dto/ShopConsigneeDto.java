package cn.edu.xmu.oomall.shop.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 */
@NoArgsConstructor
@Data
public class ShopConsigneeDto {
    /**
     * 店铺联系人姓名
     */
    @NotBlank(message = "{Shop.consignee.notblank}")
    private String consignee;
    
    /**
     * 联系电话
     */
    @NotBlank(message = "{Shop.mobile.notblank}")
    private String mobile;

    @NotNull(message = "{Shop.regionId.notnull}")
    private Long regionId;

    @NotBlank(message = "{Shop.address.notblank}")
    private String address;
}
