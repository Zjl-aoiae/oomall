package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @Audit(departName = "shops")
    public ReturnObject createServiceOrder(@PathVariable Long shopId,
                                           @PathVariable Long id,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        log.debug("createServiceOrder: shopId = {}, aftersaleId = {}", shopId, id);
        ServiceOrder serviceOrder = serviceOrderService.createService(shopId, id, user);
        return new ReturnObject(ReturnNo.CREATED, serviceOrder);
    }
}
