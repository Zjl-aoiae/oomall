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
    @NotBlank(message = "店铺联系人姓名不能为空")
    private String consignee;
    
    /**
     * 联系电话
     */
    @NotBlank(message = "店铺联系人电话不能为空")
    private String mobile;

    @NotNull(message = "地区必填")
    private Long regionId;

    @NotBlank(message = "店铺联系人详细地址不能为空")
    private String address;
}
