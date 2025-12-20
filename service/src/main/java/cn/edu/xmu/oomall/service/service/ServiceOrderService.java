//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.controller.dto.AcceptServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.CreateServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.FinishServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.ReceiveServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 服务单服务
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class ServiceOrderService {

    private final ServiceOrderDao serviceOrderDao;

    /**
     * 创建服务单（内部接口）
     */
    public ServiceOrder createServiceOrder(Long shopId, Long productId, Long maintainerId, 
                                           CreateServiceOrderDto dto, UserToken user) {
        ServiceOrder serviceOrder = new ServiceOrder();
        serviceOrder.setShopId(shopId);
        serviceOrder.setProductId(productId);
        serviceOrder.setMaintainerId(maintainerId);
        serviceOrder.setType(dto.getType());
        
        if (Objects.nonNull(dto.getConsignee())) {
            serviceOrder.setRegionId(dto.getConsignee().getRegionId());
            serviceOrder.setAddress(dto.getConsignee().getAddress());
            serviceOrder.setConsignee(dto.getConsignee().getName());
            serviceOrder.setMobile(dto.getConsignee().getMobile());
        }
        
        return serviceOrderDao.insert(serviceOrder, user);
    }

    /**
     * 商户查询服务单列表
     */
    public PageDto<ServiceOrder> getServiceOrdersByShop(Long shopId, Byte status, 
                                                         Integer page, Integer pageSize, UserToken user) {
        List<ServiceOrder> list = serviceOrderDao.retrieveByShopId(shopId, status, page, pageSize);
        return new PageDto<>(list, page, pageSize);
    }

    /**
     * 商户查询服务单详情
     */
    public ServiceOrder getServiceOrderByIdForShop(Long shopId, Long id, UserToken user) {
        return serviceOrderDao.findByIdAndShopId(id, shopId);
    }

    /**
     * 服务商查询服务单列表
     */
    public PageDto<ServiceOrder> getServiceOrdersByMaintainer(Long maintainerId, Byte status,
                                                                Integer page, Integer pageSize, UserToken user) {
        List<ServiceOrder> list = serviceOrderDao.retrieveByMaintainerId(maintainerId, status, page, pageSize);
        return new PageDto<>(list, page, pageSize);
    }

    /**
     * 服务商查询服务单详情
     */
    public ServiceOrder getServiceOrderByIdForMaintainer(Long maintainerId, Long id, UserToken user) {
        return serviceOrderDao.findByIdAndMaintainerId(id, maintainerId);
    }

    /**
     * 服务商接受服务单
     */
    public void acceptServiceOrder(Long maintainerId, Long id, AcceptServiceOrderDto dto, UserToken user) {
        ServiceOrder serviceOrder = serviceOrderDao.findByIdAndMaintainerId(id, maintainerId);
        
        if (!Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PENDING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("服务单(id=%d)只能在待接受状态接受", id));
        }
        
        if (dto.getConfirm()) {
            serviceOrder.setStatus(ServiceOrder.STATUS_ACCEPTED);
            serviceOrder.setMaintainerName(dto.getMaintainerName());
            serviceOrder.setMaintainerMobile(dto.getMaintainerMobile());
            
            // TODO: 当类型为寄件时，需要产生一个上门取件的物流单与之关联
            
        } else {
            serviceOrder.setStatus(ServiceOrder.STATUS_REFUSED);
            // TODO: 重新派单，派给下一优先级的服务商
        }
        
        serviceOrderDao.save(serviceOrder, user);
    }

    /**
     * 服务商拒绝服务单
     */
    public void refuseServiceOrder(Long maintainerId, Long id, UserToken user) {
        ServiceOrder serviceOrder = serviceOrderDao.findByIdAndMaintainerId(id, maintainerId);
        
        if (!Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PENDING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("服务单(id=%d)只能在待接受状态拒绝", id));
        }
        
        serviceOrder.setStatus(ServiceOrder.STATUS_REFUSED);
        serviceOrderDao.save(serviceOrder, user);
        
        // TODO: 重新派单，派给下一优先级的服务商
    }

    /**
     * 服务商收到寄出商品
     */
    public void receiveServiceOrder(Long maintainerId, Long id, ReceiveServiceOrderDto dto, UserToken user) {
        ServiceOrder serviceOrder = serviceOrderDao.findByIdAndMaintainerId(id, maintainerId);
        
        if (!serviceOrder.isShippingType()) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format("服务单(id=%d)不是寄件类型", id));
        }
        
        if (!Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_ACCEPTED) 
            && !Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PROCESSING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("服务单(id=%d)状态不允许此操作", id));
        }
        
        if (dto.getAccepted()) {
            serviceOrder.setStatus(ServiceOrder.STATUS_PROCESSING);
        } else {
            // 如果商品不合格，可能需要特殊处理
            serviceOrder.setStatus(ServiceOrder.STATUS_PROCESSING);
        }
        
        if (Objects.nonNull(dto.getResult())) {
            serviceOrder.setResult(dto.getResult());
        }
        
        serviceOrderDao.save(serviceOrder, user);
    }

    /**
     * 服务商完成服务
     */
    public void finishServiceOrder(Long maintainerId, Long id, FinishServiceOrderDto dto, UserToken user) {
        ServiceOrder serviceOrder = serviceOrderDao.findByIdAndMaintainerId(id, maintainerId);
        
        if (!Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PROCESSING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("服务单(id=%d)只能在处理中状态完成", id));
        }
        
        serviceOrder.setStatus(ServiceOrder.STATUS_FINISHED);
        if (Objects.nonNull(dto.getResult())) {
            serviceOrder.setResult(dto.getResult());
        }
        
        serviceOrderDao.save(serviceOrder, user);
    }

    /**
     * 服务商取消服务单
     */
    public void cancelServiceOrder(Long maintainerId, Long id, UserToken user) {
        ServiceOrder serviceOrder = serviceOrderDao.findByIdAndMaintainerId(id, maintainerId);
        
        if (!Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PENDING)
            && !Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_ACCEPTED)
            && !Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PROCESSING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("服务单(id=%d)状态不允许取消", id));
        }
        
        serviceOrder.setStatus(ServiceOrder.STATUS_CANCELLED);
        serviceOrderDao.save(serviceOrder, user);
    }

    /**
     * 商户取消服务单
     */
    public void cancelServiceOrderByShop(Long shopId, Long id, UserToken user) {
        ServiceOrder serviceOrder = serviceOrderDao.findByIdAndShopId(id, shopId);
        
        if (!Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PENDING)
            && !Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_ACCEPTED)
            && !Objects.equals(serviceOrder.getStatus(), ServiceOrder.STATUS_PROCESSING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("服务单(id=%d)状态不允许取消", id));
        }
        
        serviceOrder.setStatus(ServiceOrder.STATUS_CANCELLED);
        serviceOrderDao.save(serviceOrder, user);
    }
}

