//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接受服务单DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AcceptServiceOrderDto {
    @NotNull(message = "确认标识不能为空")
    private Boolean confirm;

    @NotBlank(message = "服务商姓名不能为空")
    private String maintainerName;

    @NotBlank(message = "服务商手机号不能为空")
    private String maintainerMobile;
}

