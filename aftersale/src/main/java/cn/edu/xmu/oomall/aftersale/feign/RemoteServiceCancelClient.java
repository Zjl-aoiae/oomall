package cn.edu.xmu.oomall.aftersale.feign;

import cn.edu.xmu.javaee.core.model.ReturnObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 服务单取消接口：商户/平台取消服务单。
 */
@FeignClient(
        name = "remote-service-cancel",
        url = "${feign.client.config.remote-service-cancel.url}"
)
public interface RemoteServiceCancelClient {

    @DeleteMapping("/shops/{shopId}/services/{id}")
    ReturnObject cancelService(@PathVariable("shopId") Long shopId,
                               @PathVariable("id") String serviceId);
}
