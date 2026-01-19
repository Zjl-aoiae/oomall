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
     * 店铺联系人姓名和电话
     */
    @NotBlank(message = "Shop.contacts_not_null")
    private String consignee;
    @NotBlank(message = "Shop.mobile_not_null")
    private String mobile;

    @NotNull(message = "Shop.regionId_not_null")
    private Long regionId;

    @NotBlank(message = "Shop.address_not_null")
    private String address;
}
