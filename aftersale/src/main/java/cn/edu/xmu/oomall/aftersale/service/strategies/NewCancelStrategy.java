package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 新增：待审核(0)状态的取消策略。
 */
@Component
@Slf4j
public class NewCancelStrategy implements AftersaleCancelStrategy {
    private static final int STATUS_NEW = 0;
    private static final int STATUS_CANCELED = 1;

    @Override
    public boolean supports(Integer status) {
        return STATUS_NEW == status;
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, String reason) {
        log.info("顾客在待审核阶段取消售后单{}，原因:{}", aftersaleOrder.getId(), reason);
        aftersaleOrder.setStatus(STATUS_CANCELED);
        aftersaleOrder.setReasonCustomer(reason); // 新增：记录顾客取消原因
        aftersaleOrder.setConfirmTime(LocalDateTime.now());
    }
}
