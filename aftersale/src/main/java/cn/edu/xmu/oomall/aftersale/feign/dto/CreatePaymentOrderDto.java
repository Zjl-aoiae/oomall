package cn.edu.xmu.oomall.aftersale.feign.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreatePaymentOrderDto {
    private String outNo;
    private String description;
    private String timeExpire;
    private String timeBegin;
    private Long amount;
    private Integer divAmount;
}