//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.StatusVo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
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
    private final MessageSource messageSource;    /**
     * 获得店铺的所有状态
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/states")
    public ReturnObject retrieveShopStates() {
        List<StatusVo> statusList = Shop.STATUSNAMES.keySet().stream()
                .map(key -> {
                    String nameKey = Shop.STATUSNAMES.get(key);
                    String name = messageSource.getMessage(nameKey, null, LocaleContextHolder.getLocale());
                    return new StatusVo(key, name);
                })
                .collect(Collectors.toList());
        return new ReturnObject(statusList);
    }

    /**
     * 商户申请商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */    @PostMapping("")
    @Audit(departName = "shops")
    public ReturnObject createShops(@Validated @RequestBody ShopDto shopDto, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        UserToken loginUser = UserContext.getLoginUser();
        if(!NOSHOP.equals(loginUser.getDepartId())) {
            throw new BusinessException(ReturnNo.SHOP_USER_HASSHOP, String.format(ReturnNo.SHOP_USER_HASSHOP.getMessage(), loginUser.getId()));
        }
        
        Shop shop = new Shop();
        shop.setName(shopDto.getName());
        shop.setConsignee(shopDto.getConsignee().getConsignee());
        shop.setAddress(shopDto.getConsignee().getAddress());
        shop.setMobile(shopDto.getConsignee().getMobile());
        shop.setRegionId(shopDto.getConsignee().getRegionId());
        shop.setFreeThreshold(0); // 由于该字段非空，而创建商户时并不可选（数据库中暂时没实现取一个默认值，因此在这里手动赋值）

        IdNameTypeVo ret = this.shopService.createShop(shop, loginUser);
        return new ReturnObject(ReturnNo.CREATED, ret);
    }

    /**
     * 顾客查询商铺信息(只返回上线和下线状态的商铺)
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("")
    public ReturnObject retrieveShops(@RequestParam(required = false) String name,
                                      @RequestParam(required = false,defaultValue = "1") Integer page,
                                      @RequestParam(required = false,defaultValue = "10") Integer pageSize){
        List<Shop> ret = this.shopService.findShopByName(name, page, pageSize);

        return new ReturnObject(new PageDto<>(ret.stream().map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build()).collect(Collectors.toList()), page, pageSize));
    }

    /**
     * 商户修改商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject updateShop(@PathVariable("id") Long id,
                                   @Validated @RequestBody ShopModifyDto vo,
                                   @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        log.debug("updateShop: id ={}", id);        Shop shop = CloneFactory.copy(new Shop(), vo);
        shop.setConsignee(vo.getConsignee());
        shop.setAddress(vo.getAddress());
        shop.setMobile(vo.getMobile());
        shop.setRegionId(vo.getRegionId());
        shop.setId(id);

        this.shopService.updateShop(shop, user);
        return new ReturnObject();
    }

    /**
     * 平台管理员或商户关闭店铺(只有下线的商铺才能关闭)
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @DeleteMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject deleteShop(@PathVariable("id") Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken){
        this.shopService.deleteShop(id, userToken);
        return new ReturnObject();
    }

    /**
     * 商户获得商铺信息
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject findShopById(@PathVariable("id") Long id){
        log.debug("findShopById: id = {}", id);
        ShopVo shop = shopService.findShopById(id);
        log.debug("findShopById: shop = {}", shop);
        return new ReturnObject(shop);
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
        if (!PLATFORM.equals(id)) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, String.format(ReturnNo.RESOURCE_ID_OUTSCOPE.getMessage(), "商铺", id, id));
        }
        List<Shop> shops = this.shopService.findAllShops(status, name, page, pageSize);
       return new ReturnObject(new PageDto<>(shops.stream().map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build()).collect(Collectors.toList()), page, pageSize));
    }    /**
     * 平台管理人员审核商铺信息
     * token中的shopId只能为0，否则出17错误
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping ("/{shopId}/audit")
    @Audit(departName = "shops")
    public ReturnObject updateShopAudit(@PathVariable("shopId") Long shopId, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken userToken, @Validated @RequestBody ShopAuditDto shopAuditDto){
        if (!PLATFORM.equals(userToken.getDepartId())) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, String.format(ReturnNo.RESOURCE_ID_OUTSCOPE.getMessage(), "商铺", shopId, userToken.getDepartId()));
        }
        this.shopService.updateShopAudit(shopId, userToken, shopAuditDto.getConclusion());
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
        this.shopService.onlineShop(id, userToken);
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
        this.shopService.offlineShop(id, userToken);
        return new ReturnObject();
    }
}
