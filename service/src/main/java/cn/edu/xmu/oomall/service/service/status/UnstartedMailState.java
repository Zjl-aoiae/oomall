package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import lombok.extern.slf4j.Slf4j;

/**
 * 已有服务商接单但还没开始服务 + 寄件服务的处理类
 */
@Slf4j
public class UnstartedMailState implements ServiceOrderStatus {
    @Override
    public void cancelServiceOrder(ServiceOrder serviceOrder, String reason) {
        // 调用快递模块返回（不需要对express类做具体操作）
        log.info("顾客寄出的快递直接返回");
        // 标记为取消
        serviceOrder.setStatus(ServiceOrder.STATUS_CANCELED);
        serviceOrder.setResult(reason);
    }
}

