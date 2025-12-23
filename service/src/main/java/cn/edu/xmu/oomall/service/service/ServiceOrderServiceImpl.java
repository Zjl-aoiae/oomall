package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ServiceOrderServiceImpl implements ServiceOrderService {

    private final ServiceOrderDao serviceOrderDao;

    @Autowired
    public ServiceOrderServiceImpl(ServiceOrderDao serviceOrderDao) {
        this.serviceOrderDao = serviceOrderDao;
    }

    @Override
    public ServiceOrder createService(Long shopId, Long serviceId, ServiceOrderDto serviceOrderDto) {
        // 对应 [shopId == NULL] → SHOP_ERROR
//        if (shopId == null) {
//            throw new BusinessException(ReturnNo.SHOP_ERROR);
//        }
        // 时序图 2：调用 Dao 的 create(shopId, serviceId)
        return serviceOrderDao.create(shopId, serviceId,serviceOrderDto);

    }

    @Override
    public void cancelServiceOrder(Long providerId, Long id, String reason) {
        // 时序图第2步：查询服务单
        ServiceOrder serviceOrder = serviceOrderDao.findById(id);
        
        // 时序图第3步：Alt片段 - 验证条件
        if (serviceOrder == null) {
            log.error("取消服务单失败：服务单ID不存在，id={}", id);
            throw new BusinessException(ReturnNo.SERVICE_NULL_ID);
        }
        if (serviceOrder.getServiceProviderId() == null || !providerId.equals(serviceOrder.getServiceProviderId())) {
            log.error("取消服务单失败：服务单不属于该服务商，serviceOrderId={}, serviceProviderId={}, requestProviderId={}", 
                    id, serviceOrder.getServiceProviderId(), providerId);
            throw new BusinessException(ReturnNo.SERVICE_WRONG_PROVIDERID);
        }
        // 检查已完成状态不允许取消，进行中状态可以取消
        if (serviceOrder.getStatus() == ServiceOrder.STATUS_FINISHED) {
            log.error("取消服务单失败：服务单状态不允许此操作，serviceOrderId={}, status={}（已完成）", id, serviceOrder.getStatus());
            throw new BusinessException(ReturnNo.SERVICE_WRONG_STATUS);
        }
        // 检查已取消状态不允许再次取消
        if (serviceOrder.getStatus() == ServiceOrder.STATUS_CANCELED) {
            log.error("取消服务单失败：服务单状态不允许此操作，serviceOrderId={}, status={}（已取消）", id, serviceOrder.getStatus());
            throw new BusinessException(ReturnNo.SERVICE_WRONG_STATUS);
        }
        
        // 时序图第7步：调用实体自己的cancel方法
        serviceOrder.cancel(reason);
        
        // 时序图第9步：保存（使用扩展后的save方法，会自动判断插入或更新）
        serviceOrderDao.save(serviceOrder);
    }
}
