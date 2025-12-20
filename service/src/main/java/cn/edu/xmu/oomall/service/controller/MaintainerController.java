//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.controller.dto.AcceptServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.FinishServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.dto.ReceiveServiceOrderDto;
import cn.edu.xmu.oomall.service.controller.vo.ServiceOrderVo;
import cn.edu.xmu.oomall.service.controller.vo.SimpleServiceOrderVo;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 服务商服务单控制器
 */
@RestController
@RequestMapping(value = "/maintainers", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class MaintainerController {

    private final ServiceOrderService serviceOrderService;

    /**
     * 服务商查询服务单列表
     */
    @GetMapping("/{did}/services")
    public ReturnObject getServiceOrders(@PathVariable("did") Long maintainerId,
                                         @RequestParam(required = false) Byte status,
                                         @RequestParam(required = false, defaultValue = "1") Integer page,
                                         @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                         @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        PageDto<ServiceOrder> pageDto = serviceOrderService.getServiceOrdersByMaintainer(maintainerId, status, page, pageSize, user);
        List<SimpleServiceOrderVo> voList = pageDto.getList().stream()
                .map(SimpleServiceOrderVo::new)
                .collect(Collectors.toList());
        return new ReturnObject(new PageDto<>(voList, pageDto.getPage(), pageDto.getPageSize()));
    }

    /**
     * 服务商查询服务单详情
     */
    @GetMapping("/{did}/services/{id}")
    public ReturnObject getServiceOrderById(@PathVariable("did") Long maintainerId,
                                            @PathVariable("id") Long id,
                                            @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        ServiceOrder serviceOrder = serviceOrderService.getServiceOrderByIdForMaintainer(maintainerId, id, user);
        return new ReturnObject(new ServiceOrderVo(serviceOrder));
    }

    /**
     * 服务商接受服务单
     */
    @PutMapping("/{did}/services/{id}/accept")
    @Audit(departName = "services")
    public ReturnObject acceptServiceOrder(@PathVariable("did") Long maintainerId,
                                           @PathVariable("id") Long id,
                                           @Validated @RequestBody AcceptServiceOrderDto dto,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        serviceOrderService.acceptServiceOrder(maintainerId, id, dto, user);
        return new ReturnObject();
    }

    /**
     * 服务商拒绝服务单
     */
    @PutMapping("/{did}/services/{id}/refuse")
    @Audit(departName = "services")
    public ReturnObject refuseServiceOrder(@PathVariable("did") Long maintainerId,
                                           @PathVariable("id") Long id,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        serviceOrderService.refuseServiceOrder(maintainerId, id, user);
        return new ReturnObject();
    }

    /**
     * 服务商收到寄出商品
     */
    @PutMapping("/{did}/services/{id}/receive")
    @Audit(departName = "services")
    public ReturnObject receiveServiceOrder(@PathVariable("did") Long maintainerId,
                                            @PathVariable("id") Long id,
                                            @Validated @RequestBody ReceiveServiceOrderDto dto,
                                            @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        serviceOrderService.receiveServiceOrder(maintainerId, id, dto, user);
        return new ReturnObject();
    }

    /**
     * 服务商完成服务
     */
    @PutMapping("/{did}/services/{id}/finish")
    @Audit(departName = "services")
    public ReturnObject finishServiceOrder(@PathVariable("did") Long maintainerId,
                                           @PathVariable("id") Long id,
                                           @Validated @RequestBody FinishServiceOrderDto dto,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        serviceOrderService.finishServiceOrder(maintainerId, id, dto, user);
        return new ReturnObject();
    }

    /**
     * 服务商取消服务单
     */
    @DeleteMapping("/{did}/services/{id}")
    @Audit(departName = "services")
    public ReturnObject cancelServiceOrder(@PathVariable("did") Long maintainerId,
                                           @PathVariable("id") Long id,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        serviceOrderService.cancelServiceOrder(maintainerId, id, user);
        return new ReturnObject();
    }
}

