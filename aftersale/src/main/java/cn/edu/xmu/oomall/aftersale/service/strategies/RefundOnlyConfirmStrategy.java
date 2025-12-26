package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.feign.RemotePaymentOrderClient;
import cn.edu.xmu.oomall.aftersale.feign.dto.CreatePaymentOrderDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Time;
import java.time.LocalDateTime;

// 2. 仅退款策略
@Component
@Slf4j
public class RefundOnlyConfirmStrategy implements AftersaleConfirmStrategy {

    RemotePaymentOrderClient remotePaymentOrderClient;

    @Override
    public boolean supports(Confirm confirm) {
        return Confirm.RefundOnly.equals(confirm);
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, ConfirmDto dto) {
        log.debug("处理仅退款确认");

        aftersaleOrder.setConfirmTime(LocalDateTime.now());

        // 创建支付单
//        CreatePaymentOrderDto paymentOrderDto = new CreatePaymentOrderDto();
//        paymentOrderDto.setAmount(aftersaleOrder.getApplyRefundAmount());
//        paymentOrderDto.setDescription(aftersaleOrder.getReasonShop());
//        paymentOrderDto.setDivAmount(aftersaleOrder.getQuantity());
//        paymentOrderDto.setTimeBegin(String.valueOf(LocalDateTime.now()));
//        paymentOrderDto.setTimeExpire(String.valueOf(LocalDateTime.now().plusMinutes(30)));
//
//        remotePaymentOrderClient.createPaymentOrder(0, paymentOrderDto);

        log.info("商家退款，售后单{}结束。", aftersaleOrder.getId().toString());
        aftersaleOrder.setStatus(5);     // 已完成
    }
}