package cn.edu.xmu.oomall.payment.adapter.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDateTime;

@NoArgsConstructor
@Data
public class AlipayNotifyDto {

    @NotNull
    @JsonProperty(value = "app_id")
    private String appId;

    @NotNull
    @JsonProperty(value = "trade_no")
    private String tradeNo;

    @NotNull
    @JsonProperty(value = "out_trade_no")
    private String outTradeNo;

    @NotNull
    @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME)
    @JsonProperty(value = "gmt_payment")
    private LocalDateTime gmtPayment;

    @NotNull
    @JsonProperty(value = "trade_status")
    private String tradeStatus;

    @NotNull
    @JsonProperty(value = "recipet_amount")
    private Long receiptAmount;

}
