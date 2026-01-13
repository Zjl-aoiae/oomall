//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.oomall.shop.controller.dto.ShopAuditDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopModifyDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.ShopService;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 * 商铺管理员控制器
 */
@RestController
@RequestMapping(value = "/platforms/{did}", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class AdminShopController {

    private final ShopService shopService;

    /**
     * 平台管理人员查询商铺信息（会返回所有状态的商铺）
     * @param did 管理员id，PLATFORM
     * @param status 商铺状态
     * @param name 商铺名称
     * @param page 页码
     * @param pageSize 每页数量
     * @return 商铺列表
     */
    @GetMapping("/shops")
    @Audit(departName = "platforms")
    public ReturnObject retrieveAllShops(@PathVariable Long did,
                                         @RequestParam(required = false) Byte status,
                                         @RequestParam(required = false) String name,
                                         @RequestParam(required = false, defaultValue = "1") Integer page,
                                         @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        validatePlatformPermission(did, did);
        List<Shop> shops = this.shopService.findAllShops(status, name, page, pageSize);
        return new ReturnObject(new PageDto<>(shops.stream().map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build()).collect(Collectors.toList()), page, pageSize));
    }

    /**
     * 平台管理人员审核商铺信息
     * @param did 管理员id，PLATFORM
     * @param shopId 商铺id
     * @param shopAuditDto 审核信息
     * @return
     */
    @PutMapping("/shops/{shopId}/audit")
    @Audit(departName = "platforms")
    public ReturnObject updateShopAudit(@PathVariable Long did, @PathVariable Long shopId, @Validated @RequestBody ShopAuditDto shopAuditDto) {
        validatePlatformPermission(did, shopId);
        this.shopService.updateShopAudit(shopId, shopAuditDto.getConclusion());
        return new ReturnObject(ReturnNo.OK);
    }

    /**
     * 验证平台权限，如果不是平台管理员则抛出异常
     * @param did 管理员ID
     * @param resourceId 资源ID
     */
    private void validatePlatformPermission(Long did, Long resourceId) {
        if (!PLATFORM.equals(did)) {
            String[] args = new String[] {"${Shop.name}", resourceId.toString(), did.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }
}
