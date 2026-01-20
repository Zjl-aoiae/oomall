//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 */
@NoArgsConstructor
@Data
public class ShopDto {
    @NotBlank(message = "Shop.name_not_null")
    private String name;

    /**
     * 联系人信息
     */
    private ShopConsigneeDto consigneeDto;

}
