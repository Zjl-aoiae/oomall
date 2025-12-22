package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// 1. 服务类售后策略
@Component
@Slf4j
public class ServiceConfirmStrategy implements AftersaleConfirmStrategy {
    
    private final RemoteServiceOrderFeignClient remoteServiceOrderFeignClient;
    
    public ServiceConfirmStrategy(RemoteServiceOrderFeignClient remoteServiceOrderFeignClient) {
        this.remoteServiceOrderFeignClient = remoteServiceOrderFeignClient;
    }
    
    @Override
    public boolean supports(Confirm confirm) {
        return Confirm.Service.equals(confirm);
    }
    
    @Override
    public void execute(AftersaleOrder aftersaleOrder, ConfirmDto dto) {
        log.debug("处理服务类售后确认");
        
        aftersaleOrder.setStatus(3);    // 待服务
        aftersaleOrder.setConfirmTime(LocalDateTime.now());

        log.info("商家选择联系服务商，售后单{}关联了一个新的服务单", aftersaleOrder.getId().toString());

        // 调用远程服务创建服务订单
        ServiceOrderDto serviceOrderDto = new ServiceOrderDto(
            dto.getServiceType(),
            aftersaleOrder.getContact(),
            aftersaleOrder.getMobile(),
            aftersaleOrder.getAddress(),
                0
        );
        ReturnObject returnObject = remoteServiceOrderFeignClient
            .createServiceOrder(aftersaleOrder.getShopId(), aftersaleOrder.getId(), serviceOrderDto);
    }
}





