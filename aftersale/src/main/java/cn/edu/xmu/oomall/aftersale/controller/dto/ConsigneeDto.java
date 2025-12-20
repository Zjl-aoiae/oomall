//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收货人信息DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ConsigneeDto {
    @NotNull(message = "地区ID不能为空")
    private Long regionId;

    @NotBlank(message = "地址不能为空")
    private String address;

    @NotBlank(message = "收货人姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    private String mobile;
}


