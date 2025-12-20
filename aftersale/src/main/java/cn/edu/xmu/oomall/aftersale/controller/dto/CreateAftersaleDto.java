//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建售后单DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CreateAftersaleDto {
    @NotNull(message = "售后类型不能为空")
    private Byte type;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    private Long quantity;

    private String reason;

    @Valid
    private ConsigneeDto consignee;
}


