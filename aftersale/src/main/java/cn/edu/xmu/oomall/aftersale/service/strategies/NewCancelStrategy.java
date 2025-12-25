package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
import cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus;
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

    @Override
    public boolean supports(Integer status) {
        return STATUS_NEW == status;
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, String reason, CancelOperator operator) {
        log.info("{} 在待审核阶段取消售后单{}，原因:{}", operator, aftersaleOrder.getId(), reason);
        aftersaleOrder.setStatus(AftersaleStatus.CANCELED);
        aftersaleOrder.setReasonCustomer(reason);
        aftersaleOrder.setConfirmTime(LocalDateTime.now());
    }
}
