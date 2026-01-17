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
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.controller.dto.ShopAuditDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopModifyDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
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
 * 商铺有关API
 */
@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ShopController {

    private final ShopService shopService;
    private final MessageSource messageSource;

    /**
     * 获得店铺的所有状态
     */
    @GetMapping("/states")
    public ReturnObject retrieveShopStates() {
        List<StatusDto> dtoList = Shop.STATUSNAMES.keySet().stream()
                .map(key -> new StatusDto(key, Shop.STATUSNAMES.get(key)))
                .collect(Collectors.toList());
        dtoList.forEach(dto -> {
            String nameKey = dto.getName();
            String name = messageSource.getMessage(nameKey, null, LocaleContextHolder.getLocale());
            dto.setName(name);
        });
        return new ReturnObject(dtoList);
    }

    /**
     * 商户申请商铺
     * 系统不允许一个用户开两家店铺，需检查token中的shopid是否为-1且在已有店铺中该用户未开店
     */
    @PostMapping("")
    @Audit(departName = "shops")
    public ReturnObject createShops(@Validated @RequestBody ShopDto shopDto) {
        UserToken user = UserContext.getLoginUser();
        if (NOSHOP != user.getDepartId() || PLATFORM.equals(user.getDepartId())) {
            String[] args = new String[] { user.getId().toString() };
            throw new BusinessException(ReturnNo.SHOP_USER_HASSHOP, JacksonUtil.toJson(args));
        }
        Shop shop = CloneFactory.copy(new Shop(), shopDto);
        shop.setFreeThreshold(0);

        IdNameTypeVo ret = this.shopService.createShop(shop, user);
        return new ReturnObject(ReturnNo.CREATED, ret);
    }

    /**
     * 顾客查询商铺信息(只返回上线和下线状态的商铺)
     */
    @GetMapping("")
    public ReturnObject retrieveShops(@RequestParam(required = false) String name,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<Shop> ret = this.shopService.findShopByName(name, page, pageSize);
        return new ReturnObject(new PageDto<>(ret.stream()
                .map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build())
                .collect(Collectors.toList()), page, pageSize));
    }

    /**
     * 商户修改商铺信息
     * 用户在关闭态以外的状态均可以修改
     */
    @PutMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject updateShop(@PathVariable("id") Long id,
            @Validated @RequestBody ShopModifyDto vo) {
        UserToken user = UserContext.getLoginUser();
        log.debug("updateShop: id ={}", id);
        Shop shop = CloneFactory.copy(new Shop(), vo);
        shop.setId(id);

        this.shopService.updateShop(shop, user);
        return new ReturnObject();
    }

    /**
     * 平台管理员或商户关闭店铺(只有下线的商铺才能关闭)
     */
    @DeleteMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject deleteShop(@PathVariable("id") Long id) {
        UserToken user = UserContext.getLoginUser();
        this.shopService.deleteShop(id, user);
        return new ReturnObject();
    }

    /**
     * 商户获得商铺信息
     * 需检查shopId是否与访问者的一致
     */
    @GetMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject findShopById(@PathVariable("id") Long id) {
        log.debug("findShopById: id = {}", id);
        ShopVo shop = shopService.findShopById(id);
        log.debug("findShopById: shop = {}", shop);
        return new ReturnObject(shop);
    }

    /**
     * 平台管理人员查询商铺信息（会返回所有状态的商铺）
     * id只能为0，否则OUT_SCOPE错误
     */
    @GetMapping("/{id}/shops")
    @Audit(departName = "shops")
    public ReturnObject retrieveAllShops(@PathVariable("id") Long id,
            @RequestParam(required = false) Byte status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        if (!PLATFORM.equals(id)) {
            String[] args = new String[] { "${Shop.name}", id.toString(), id.toString() };
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
        List<Shop> shops = this.shopService.findAllShops(status, name, page, pageSize);
        return new ReturnObject(new PageDto<>(shops.stream()
                .map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build())
                .collect(Collectors.toList()), page, pageSize));
    }

    /**
     * 平台管理人员审核商铺信息
     * token中的shopId只能为0，否则出17错误
     */
    @PutMapping("/{shopId}/audit")
    @Audit(departName = "shops")
    public ReturnObject updateShopAudit(@PathVariable("shopId") Long shopId,
            @Validated @RequestBody ShopAuditDto shopAuditDto) {
        UserToken user = UserContext.getLoginUser();
        if (!PLATFORM.equals(user.getDepartId())) {
            String[] args = new String[] { "${Shop.name}", shopId.toString(), shopId.toString() };
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
        this.shopService.updateShopAudit(shopId, user, shopAuditDto.getConclusion());
        return new ReturnObject();
    }

    /**
     * 商户上线店铺
     * 需在下线态
     */
    @PutMapping("/{id}/online")
    @Audit(departName = "shops")
    public ReturnObject updateShopOnline(@PathVariable("id") Long id) {
        UserToken user = UserContext.getLoginUser();
        this.shopService.onlineShop(id, user);
        return new ReturnObject();
    }

    /**
     * 商户下线店铺
     * 需在上线态
     */
    @PutMapping("/{id}/offline")
    @Audit(departName = "shops")
    public ReturnObject updateShopOffline(@PathVariable("id") Long id) {
        UserToken user = UserContext.getLoginUser();
        this.shopService.offlineShop(id, user);
        return new ReturnObject();
    }
}
