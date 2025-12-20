//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审核售后单DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ConfirmAftersaleDto {
    @NotNull(message = "审核结果不能为空")
    private Boolean confirm;

    private String conclusion;

    private Byte type;
}


