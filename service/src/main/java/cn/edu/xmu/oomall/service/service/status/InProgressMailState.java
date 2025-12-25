package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import lombok.extern.slf4j.Slf4j;

/**
 * 已有服务商接单并已经开始服务 + 寄件服务的处理类
 */
@Slf4j
public class InProgressMailState implements ServiceOrderStatus {
    @Override
    public void cancelServiceOrder(ServiceOrder serviceOrder, String reason) {
        // 调用快递模块返回（不需要对express类做具体操作）
        log.info("服务商将收到的快递寄回给顾客");
        // 标记为取消
        serviceOrder.setStatus(ServiceOrder.STATUS_CANCELED);
        serviceOrder.setResult(reason);
    }
}

