//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.controller.vo.ServiceOrderVo;
import cn.edu.xmu.oomall.service.controller.vo.SimpleServiceOrderVo;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商户服务单控制器
 */
@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ShopController {

    private final ServiceOrderService serviceOrderService;

    /**
     * 商户查询服务单列表
     */
    @GetMapping("/{did}/services")
    public ReturnObject getServiceOrders(@PathVariable("did") Long shopId,
                                          @RequestParam(required = false) Byte status,
                                          @RequestParam(required = false, defaultValue = "1") Integer page,
                                          @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        PageDto<ServiceOrder> pageDto = serviceOrderService.getServiceOrdersByShop(shopId, status, page, pageSize, user);
        List<SimpleServiceOrderVo> voList = pageDto.getList().stream()
                .map(SimpleServiceOrderVo::new)
                .collect(Collectors.toList());
        return new ReturnObject(new PageDto<>(voList, pageDto.getPage(), pageDto.getPageSize()));
    }

    /**
     * 商户查询服务单详情
     */
    @GetMapping("/{did}/services/{id}")
    public ReturnObject getServiceOrderById(@PathVariable("did") Long shopId,
                                            @PathVariable("id") Long id,
                                            @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        ServiceOrder serviceOrder = serviceOrderService.getServiceOrderByIdForShop(shopId, id, user);
        return new ReturnObject(new ServiceOrderVo(serviceOrder));
    }

    /**
     * 商户取消服务单
     */
    @DeleteMapping("/{did}/services/{id}")
    @Audit(departName = "services")
    public ReturnObject cancelServiceOrder(@PathVariable("did") Long shopId,
                                           @PathVariable("id") Long id,
                                           @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        serviceOrderService.cancelServiceOrderByShop(shopId, id, user);
        return new ReturnObject();
    }
}

