//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收到寄出商品DTO
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReceiveServiceOrderDto {
    @NotNull(message = "是否合格不能为空")
    private Boolean accepted;

    private String result;
}

