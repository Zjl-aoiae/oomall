//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.infrastructure.openfeign;

import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.vo.SimpleServiceOrderVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 服务模块Feign客户端
 */
@FeignClient(name = "service-service")
public interface ServiceClient {

    /**
     * 根据服务单ID获取服务单信息
     */
    @GetMapping("/internal/shops/{shopId}/services/{id}")
    InternalReturnObject<SimpleServiceOrderVo> getServiceOrderById(
            @PathVariable Long shopId,
            @PathVariable Long id
    );
}


