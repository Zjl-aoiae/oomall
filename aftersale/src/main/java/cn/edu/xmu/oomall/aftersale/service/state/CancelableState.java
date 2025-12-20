package cn.edu.xmu.oomall.aftersale.service.state;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;

import java.time.LocalDateTime;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.CANCELED;

/**
 * 可取消状态的通用实现，通过标志位决定写入顾客或商家的取消原因。
 */
public class CancelableState implements AftersaleState {

    private final int supportedStatus;
    private final boolean useCustomerReason;

    public CancelableState(int supportedStatus, boolean useCustomerReason) {
        this.supportedStatus = supportedStatus;
        this.useCustomerReason = useCustomerReason;
    }

    @Override
    public void cancel(AftersaleOrder order, String reason) {
        // 不同阶段写入不同的原因字段
        if (useCustomerReason) {
            order.setReasonCustomer(reason);
        } else {
            order.setReasonShop(reason);
        }
        // 转为已取消并记录时间
        order.setStatus(CANCELED);
        order.setConfirmTime(LocalDateTime.now());
    }

    @Override
    public boolean supports(Integer status) {
        return status != null && status == supportedStatus;
    }
}
