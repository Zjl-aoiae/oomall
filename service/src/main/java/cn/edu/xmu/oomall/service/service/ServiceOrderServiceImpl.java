package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServiceOrderServiceImpl implements ServiceOrderService {

    private final ServiceOrderDao serviceOrderDao;

    @Autowired
    public ServiceOrderServiceImpl(ServiceOrderDao serviceOrderDao) {
        this.serviceOrderDao = serviceOrderDao;
    }

    @Override
    public ServiceOrder createService(Long shopId, Long serviceId) {
        // 对应 [shopId == NULL] → SHOP_ERROR
//        if (shopId == null) {
//            throw new BusinessException(ReturnNo.SHOP_ERROR);
//        }
        // 时序图 2：调用 Dao 的 create(shopId, serviceId)
        return serviceOrderDao.create(shopId, serviceId);
    }
}
