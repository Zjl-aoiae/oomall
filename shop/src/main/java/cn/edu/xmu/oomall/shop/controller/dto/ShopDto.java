//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 */
@NoArgsConstructor
@Data
public class ShopDto {
    @NotBlank(message = "店铺名称不能为空")
    private String name;

    /**
     * 联系人信息
     */
    @JsonProperty("consignee")
    private ShopConsigneeDto consigneeInfo;

}
