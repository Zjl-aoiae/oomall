//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.dto;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 修改售后单DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ModifyAftersaleDto {
    private String reason;

    @Valid
    private ConsigneeDto consignee;
}


