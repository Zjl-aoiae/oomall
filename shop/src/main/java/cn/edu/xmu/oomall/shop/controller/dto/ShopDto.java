//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 */
@NoArgsConstructor
@Data
public class ShopDto {
    @NotBlank(message = "店铺名称不能为空")
    private String name;

    @NotBlank(message = "店铺联系人姓名不能为空")
    private String consignee;

    @NotBlank(message = "店铺联系人电话不能为空")
    private String mobile;

    @NotBlank(message = "店铺联系人详细地址不能为空")
    private String address;

    @NotNull(message = "地区必填")
    private Long regionId;

}
