//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.infrastructure.openfeign;

import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 订单模块Feign客户端
 */
@FeignClient(name = "order-service")
public interface OrderClient {

    /**
     * 根据订单明细ID获取订单明细信息
     */
    @GetMapping("/internal/orderitems/{id}")
    InternalReturnObject<OrderItemPo> getOrderItemById(@PathVariable Long id);

    /**
     * 查询可申请售后的订单明细列表
     * 已经申请过退货或者换货的订单明细不会返回
     */
    @GetMapping("/internal/customers/{customerId}/orderitems/returnable")
    InternalReturnObject<List<OrderItemPo>> getReturnableOrderItems(
            @PathVariable Long customerId,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize
    );
}


