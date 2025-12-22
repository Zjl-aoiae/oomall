package cn.edu.xmu.oomall.aftersale.feign;

import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.service.controller.dto.ServiceOrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 目标服务器的服务单Feign客户端（复用已有模型，无冗余）
 */
@FeignClient(
    name = "remote-service-order", // 自定义服务标识（与配置文件对应）
    url = "${feign.client.config.remote-service-order.url}" // 配置文件读取目标地址
)
public interface RemoteServiceOrderFeignClient {

    /**
     * 直接映射目标接口，复用已有模型：
     * - 入参：仅路径参数（已删Token）
     * - 出参：直接用其他模块的 ReturnObject<ServiceOrder>
     */
    @PostMapping("/internal/shops/{shopId}/aftersales/{id}/serviceorders")
    ReturnObject createServiceOrder(
        @PathVariable("shopId") Long shopId, // 与目标接口路径参数名完全一致
        @PathVariable("id") Long aftersaleId, // 目标接口的 {id} 对应售后ID
        @RequestBody ServiceOrderDto dto
    );
}