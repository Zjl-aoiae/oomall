package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

public interface ServiceOrderService {

    /**
     * 创建服务单
     * @param shopId    店铺 ID
     * @param serviceId 服务关联 ID（时序图中的 id，例如售后单 ID）
     * @return 创建成功的服务单 BO
     */
    ServiceOrder createService(Long shopId, Long serviceId);
}


