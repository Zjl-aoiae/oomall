package cn.edu.xmu.oomall.aftersale.feign;

import cn.edu.xmu.javaee.core.model.ReturnObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

/**
 * 物流包裹取消接口：内部商户取消运单。
 */
@FeignClient(
        name = "remote-logistics-package",
        url = "${feign.client.config.remote-logistics-package.url}"
)
public interface RemotePackageClient {

    @PutMapping("/internal/shops/{shopId}/packages/{id}/cancel")
    ReturnObject cancelPackage(@PathVariable("shopId") Long shopId,
                               @PathVariable("id") Long packageId);
}
