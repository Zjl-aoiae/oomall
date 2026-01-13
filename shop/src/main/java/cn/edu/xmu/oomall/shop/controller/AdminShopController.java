//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.StatusDto;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.controller.dto.ShopAuditDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopModifyDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.model.ShopReturnNo;
import cn.edu.xmu.oomall.shop.service.ShopService;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.*;

/**
 * 商铺状态管理权限有关API
 */

@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class AdminShopController {

    private final ShopService shopService;
    private final MessageSource messageSource;

    /**
     * 平台管理员或商户关闭店铺(只有下线的商铺才能关闭)
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @DeleteMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject deleteShop(@PathVariable("id") Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken){
        validateShopPlatformPermission(id);
        this.shopService.deleteShop(id, UserContext.getLoginUser());
        return new ReturnObject();
    }

    /**
     * 平台管理人员查询商铺信息（会返回所有状态的商铺）
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/{id}/shops")
    @Audit(departName = "shops")
    public ReturnObject retrieveAllShops(@PathVariable("id") Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken,
                                         @RequestParam(required = false) Byte status,
                                         @RequestParam(required = false) String name,
                                         @RequestParam(required = false,defaultValue = "1") Integer page,
                                         @RequestParam(required = false,defaultValue = "10") Integer pageSize){
        validatePlatformPermission(id);
        List<Shop> shops = this.shopService.findAllShops(status, name, page, pageSize);
        return new ReturnObject(new PageDto<>(shops.stream().map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build()).collect(Collectors.toList()), page, pageSize));
    }

    /**
     * 平台管理人员审核商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping ("/{shopId}/audit")
    @Audit(departName = "shops")
    public ReturnObject updateShopAudit(@PathVariable("shopId") Long shopId, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken, @Validated @RequestBody ShopAuditDto shopAuditDto){
        validatePlatformPermission(shopId);
        this.shopService.updateShopAudit(shopId, UserContext.getLoginUser(), shopAuditDto.getConclusion());
        return new ReturnObject();
    }

    /**
     * 平台管理人员或商户上线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping ("/{id}/online")
    @Audit(departName = "shops")
    public ReturnObject updateShopOnline(@PathVariable("id") Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken){
        validateShopPlatformPermission(id);
        this.shopService.onlineShop(id, UserContext.getLoginUser());
        return new ReturnObject();
    }

    /**
     * 平台管理人员或商户下线商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping("/{id}/offline")
    @Audit(departName = "shops")
    public ReturnObject updateShopOffline(@PathVariable("id") Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken){
        validateShopPlatformPermission(id);
        this.shopService.offlineShop(id, UserContext.getLoginUser());
        return new ReturnObject();
    }

    /**
     * 验证平台权限
     * @param shopId 被操作的商铺对象id
     */
    private void validatePlatformPermission(Long shopId) {
        UserToken user=UserContext.getLoginUser();
        Long did=user.getDepartId();
        if (!PLATFORM.equals(did)) {
            String[] args = new String[] {"${Shop.name}", shopId.toString(), did.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }

    /**
     * 校验操作权限
     * @param shopId 被操作的商铺对象id
     */
    private void validateShopPlatformPermission(Long shopId){
        UserToken user=UserContext.getLoginUser();
        Long did=user.getDepartId();
        if (!did.equals(shopId)&&!PLATFORM.equals(did)) {
            String[] args = new String[] {"${Shop.name}", shopId.toString(), did.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }
}
