//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.adapter.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 退款Vo
 */
@NoArgsConstructor
@Data
public class RefundTransDto {
    @NotNull(message =  "RefundTrans.AmountNotNull")
    @Min(value = 1, message = "RefundTrans.Amount")
    private Long amount;
}
