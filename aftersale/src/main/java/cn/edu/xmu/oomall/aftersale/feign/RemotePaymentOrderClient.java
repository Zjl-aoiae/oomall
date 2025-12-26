package cn.edu.xmu.oomall.aftersale.feign;

import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.aftersale.feign.dto.CreatePaymentOrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(
    name = "remote-create-payment", // 自定义服务标识（与配置文件对应）
    url = "${feign.client.config.remote-create-payment.url}"
)
public interface RemotePaymentOrderClient {

    @PostMapping("/internal/shopchannels/{id}/payments")
    ReturnObject createPaymentOrder(
            @PathVariable Integer id,
            @RequestBody CreatePaymentOrderDto Dto
    );
}
