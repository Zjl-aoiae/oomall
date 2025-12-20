//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.controller.dto.CreateServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.vo.SimpleServiceOrderVo;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 内部接口控制器
 */
@RestController
@RequestMapping(value = "/internal", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class InternalController {

    private final ServiceOrderService serviceOrderService;

    /**
     * 创建服务单（内部接口）
     */
    @PostMapping("/shops/{shopId}/products/{id}/maintainers/{maintainerId}/services")
    @Audit(departName = "services")
    public ReturnObject createServiceOrder(@PathVariable("shopId") Long shopId,
                                           @PathVariable("id") Long productId,
                                           @PathVariable("maintainerId") Long maintainerId,
                                           @Validated @RequestBody CreateServiceOrderDto dto,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        ServiceOrder serviceOrder = serviceOrderService.createServiceOrder(shopId, productId, maintainerId, dto, user);
        return new ReturnObject(ReturnNo.CREATED, new SimpleServiceOrderVo(serviceOrder));
    }
}

