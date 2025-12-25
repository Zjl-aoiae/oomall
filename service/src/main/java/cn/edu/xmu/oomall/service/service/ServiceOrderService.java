package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;

public interface ServiceOrderService {

    /**
     * 创建服务单
     * @param shopId    店铺 ID
     * @param serviceId 服务关联 ID（时序图中的 id，例如售后单 ID）
     * @return 创建成功的服务单 BO
     */

    ServiceOrder createService(Long shopId, Long serviceId, ServiceOrderDto serviceOrderDto);

    /**
     * 取消服务单（对应时序图第1步：cancelServiceOrder）
     * @param providerId 服务商ID
     * @param id 服务单ID
     * @param reason 取消原因（来自API的result参数）
     */
    void cancelServiceOrder(Long providerId, Long id, String reason);
}


