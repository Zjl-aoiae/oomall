package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;

/**
 * 已有服务商接单并已经开始服务 + 上门服务的处理类
 */
public class InProgressVisitState implements ServiceOrderStatus {
    @Override
    public void cancelServiceOrder(ServiceOrder serviceOrder, String reason) {
        // 直接标记为取消
        serviceOrder.setStatus(ServiceOrder.STATUS_CANCELED);
        serviceOrder.setResult(reason);
    }
}

