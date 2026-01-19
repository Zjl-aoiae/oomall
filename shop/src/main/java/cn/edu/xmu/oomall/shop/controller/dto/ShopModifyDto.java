//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller.dto;

import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 店家修改店铺信息请求DTO
 * 根据新API定义，使用扁平结构
 */
@NoArgsConstructor
@Data
@CopyTo(Shop.class)
public class ShopModifyDto {
    /**
     * 联系人姓名
     */
    @NotBlank(message = "${Shop.consignee_not_null}")
    private String consignee;

    /**
     * 联系电话
     */
    @NotBlank(message = "${Shop.mobile_not_null}")
    private String mobile;

    /**
     * 联系地址
     */
    @NotBlank(message = "${Shop.address_not_null}")
    private String address;

    /**
     * 地区id
     */
    @NotNull(message = "${Shop.regionId_not_null}")
    private Long regionId;

    /**
     * 免邮门槛
     */
    @NotNull(message = "${Shop.freeThreshold_not_null}")
    private Integer freeThreshold;
}
