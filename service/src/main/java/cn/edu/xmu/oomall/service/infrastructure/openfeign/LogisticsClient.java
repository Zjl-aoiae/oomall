//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.infrastructure.openfeign;

import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.oomall.service.infrastructure.openfeign.dto.CreateExpressDto;
import cn.edu.xmu.oomall.service.infrastructure.openfeign.vo.SimpleExpressVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 物流模块Feign客户端
 */
@FeignClient(name = "logistics-service")
public interface LogisticsClient {

    /**
     * 创建上门取件物流单
     */
    @PostMapping("/internal/shops/{shopId}/packages")
    InternalReturnObject<SimpleExpressVo> createPickupExpress(
            @PathVariable Long shopId,
            @RequestBody CreateExpressDto expressDto
    );
}

