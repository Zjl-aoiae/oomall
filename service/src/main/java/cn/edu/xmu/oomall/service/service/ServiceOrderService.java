package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 服务单服务接口
 * 对应时序图中的 `ServiceOrderServices`
 */
public interface ServiceOrderService {

    /**
     * 创建服务单（对应时序图步骤 1：CreateService(shopId, id, user)）
     *
     * @param shopId    店铺 ID
     * @param serviceId 服务关联 ID（时序图中的 id，例如售后单 ID）
     * @param user      操作人信息
     * @return 创建成功的服务单 BO
     */
    ServiceOrder createService(Long shopId, Long serviceId, UserToken user);
}

/**
 * 服务单服务实现类（对应时序图中的 ServiceOrderServices）
 */
@Service
@Slf4j
class ServiceOrderServiceImpl implements ServiceOrderService {

    private final ServiceOrderDao serviceOrderDao;

    @Autowired
    public ServiceOrderServiceImpl(ServiceOrderDao serviceOrderDao) {
        this.serviceOrderDao = serviceOrderDao;
    }

    /**
     * 时序图 1：CreateService(shopId, id, user)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceOrder createService(Long shopId, Long serviceId, UserToken user) {
        // 对应 [shopId == NULL] → SHOP_ERROR
        if (shopId == null) {
            throw new BusinessException(ReturnNo.SHOP_ERROR);
        }
        // 时序图 2：调用 Dao 的 create(serviceId)
        return serviceOrderDao.create(serviceId, user);
    }
}


