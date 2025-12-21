package cn.edu.xmu.oomall.service.service.status;

import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;

/**
 * 服务单状态接口
 * 用于处理不同状态下的取消逻辑
 */
public interface ServiceOrderStatus {
    /**
     * 取消服务单（对应时序图第8步：cancelServiceOrder）
     * @param serviceOrder 服务单对象
     * @param reason 取消原因（来自API的result参数）
     */
    void cancelServiceOrder(ServiceOrder serviceOrder, String reason);
}

