//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建服务单DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CreateServiceOrderDto {
    @NotNull(message = "服务类型不能为空")
    private Byte type;

    @Valid
    private ConsigneeDto consignee;
}

