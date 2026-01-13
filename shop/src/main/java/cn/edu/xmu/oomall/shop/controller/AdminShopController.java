//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.shop.controller.dto.ShopAuditDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 * 平台管理员商铺API
 */
@RestController
@RequestMapping(value = "/shops/{id}", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class AdminShopController {

    private final ShopService shopService;

    /**
     * 验证平台权限
     */
    private void validatePlatformPermission(Long id) {
        if (!PLATFORM.equals(id)) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE,
                    String.format(ReturnNo.RESOURCE_ID_OUTSCOPE.getMessage(), "商铺", id, id));
        }
    }

    /**
     * 平台管理人员查询商铺信息（会返回所有状态的商铺）
     * GET /shops/{id}/shops
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/shops")
    @Audit(departName = "shops")
    public ReturnObject retrieveAllShops(@PathVariable("id") Long id,
                                         @RequestParam(required = false) Byte status,
                                         @RequestParam(required = false) String name,
                                         @RequestParam(required = false, defaultValue = "1") Integer page,
                                         @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        validatePlatformPermission(id);
        List<Shop> shops = this.shopService.findAllShops(status, name, page, pageSize);
        return new ReturnObject(new PageDto<>(shops.stream()
                .map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build())
                .collect(Collectors.toList()), page, pageSize));
    }    /**
     * 平台管理人员审核商铺信息
     * PUT /shops/{shopId}/audit
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping("/audit")
    @Audit(departName = "shops")
    public ReturnObject updateShopAudit(@PathVariable("id") Long shopId,
                                        @Validated @RequestBody ShopAuditDto shopAuditDto) {
        UserToken userToken = UserContext.getLoginUser();
        if (!PLATFORM.equals(userToken.getDepartId())) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE,
                    String.format(ReturnNo.RESOURCE_ID_OUTSCOPE.getMessage(), "商铺", shopId, shopId));
        }
        this.shopService.updateShopAudit(shopId, userToken, shopAuditDto.getConclusion());
        return new ReturnObject();
    }
}
