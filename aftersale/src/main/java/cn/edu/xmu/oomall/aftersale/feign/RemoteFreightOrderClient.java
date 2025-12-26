package cn.edu.xmu.oomall.aftersale.feign;

import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.aftersale.feign.dto.CreateShippingOrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
    name = "remote-create-freight", // 自定义服务标识（与配置文件对应）
    url = "${feign.client.config.remote-create-freight.url}"
)
public interface RemoteFreightOrderClient {

    @PostMapping("/internal/shops/{shopId}/packages")
    ReturnObject createFreightOrder(
            @PathVariable Long shopId,
            @RequestBody CreateShippingOrderDto Dto
    );
}