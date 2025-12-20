//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验收售后单DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReceiveAftersaleDto {
    @NotNull(message = "验收结果不能为空")
    private Boolean confirm;

    private String conclusion;

    private String serialNo;
}


