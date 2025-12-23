package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 内部接口 - 服务单相关
 * 对应接口：POST /internal/shops/{shopId}/aftersales/{id}/serviceorders
 */
@RestController
@RequestMapping(value = "/internal", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ServiceOrderController {

    private final ServiceOrderService serviceOrderService;

    /**
     * 创建服务单
     * 对应时序图中的 CreateService(shopId, id, user)
     */
    @PostMapping("/shops/{shopId}/aftersales/{id}/serviceorders")
    // @Audit(departName = "shops")
    public ReturnObject createServiceOrder(@PathVariable Long shopId,
                                           @PathVariable Long id,
                                           @RequestBody ServiceOrderDto serviceOrderDto)
    {


        log.debug("createServiceOrder: shopId = {}, aftersaleId = {}", shopId, id);
        ServiceOrder serviceOrder = serviceOrderService.createService(shopId, id,serviceOrderDto);
        System.out.println("revieved api");
        return new ReturnObject(ReturnNo.CREATED, serviceOrder);
    }

    /**
     * 取消服务单
     * 对应接口：PUT /maintainers/{did}/service/{id}/cancel
     */
    @PutMapping("/maintainers/{did}/service/{id}/cancel")
    public ReturnObject cancelServiceOrder(
            @PathVariable("did") Long providerId,
            @PathVariable("id") Long id,
            @RequestBody(required = false) Map<String, String> body) {
        log.debug("cancelServiceOrder: providerId = {}, id = {}", providerId, id);
        
        String result = body != null ? body.get("result") : null;
        
        serviceOrderService.cancelServiceOrder(providerId, id, result);
        
        return new ReturnObject(ReturnNo.OK);
    }
}
