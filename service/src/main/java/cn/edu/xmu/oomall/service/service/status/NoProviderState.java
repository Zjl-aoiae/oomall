package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;

/**
 * 尚未有服务商接单状态的处理类
 */
public class NoProviderState implements ServiceOrderStatus {
    @Override
    public void cancelServiceOrder(ServiceOrder serviceOrder, String reason) {
        // 直接标记为取消
        serviceOrder.setStatus(ServiceOrder.STATUS_CANCELED);
        serviceOrder.setResult(reason);
    }
}

