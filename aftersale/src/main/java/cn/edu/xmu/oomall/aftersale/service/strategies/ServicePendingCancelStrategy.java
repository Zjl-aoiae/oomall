package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 新增：待服务(3)状态的取消策略，支持顾客或服务商取消。
 */
@Component
@Slf4j
public class ServicePendingCancelStrategy implements AftersaleCancelStrategy {
    private static final int STATUS_SERVICE_PENDING = 3;
    private static final int STATUS_CANCELED = 1;

    @Override
    public boolean supports(Integer status) {
        return STATUS_SERVICE_PENDING == status;
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, String reason) {
        log.info("待服务阶段取消售后单{}，原因:{}", aftersaleOrder.getId(), reason);
        aftersaleOrder.setStatus(STATUS_CANCELED);
        aftersaleOrder.setReasonShop(reason); // 新增：服务商/商家侧取消原因
        aftersaleOrder.setConfirmTime(LocalDateTime.now());
    }
}
