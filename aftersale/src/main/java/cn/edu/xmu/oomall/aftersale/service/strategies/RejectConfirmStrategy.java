package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// 4. 拒绝策略
@Component
@Slf4j
public class RejectConfirmStrategy implements AftersaleConfirmStrategy {

    @Override
    public boolean supports(Confirm confirm) {
        return Confirm.Reject.equals(confirm);
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, ConfirmDto dto) {
        log.debug("处理拒绝确认");

        aftersaleOrder.setStatus(4); // 已拒绝
        aftersaleOrder.setConfirmTime(LocalDateTime.now());
        log.info("商家拒绝售后，售后单{}结束。", aftersaleOrder.getId().toString());
    }
}