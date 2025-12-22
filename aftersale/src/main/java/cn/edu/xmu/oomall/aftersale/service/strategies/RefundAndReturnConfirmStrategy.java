package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// 3. 退款退货策略
@Component
@Slf4j
public class RefundAndReturnConfirmStrategy implements AftersaleConfirmStrategy {

    @Override
    public boolean supports(Confirm confirm) {
        return Confirm.RefundAndReturn.equals(confirm);
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, ConfirmDto dto) {
        log.debug("处理退款退货确认");

        aftersaleOrder.setStatus(2); // 待退货
        aftersaleOrder.setConfirmTime(LocalDateTime.now());

        // 创建退货物流运单
        log.info("商家选择退货退款，售后单{}等待顾客退货。", aftersaleOrder.getId().toString());
    }
}