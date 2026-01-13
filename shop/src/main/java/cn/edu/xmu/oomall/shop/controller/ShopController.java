//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.shop.controller.dto.ShopDto;
import cn.edu.xmu.oomall.shop.controller.dto.ShopModifyDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.ShopService;
import cn.edu.xmu.oomall.shop.service.vo.ShopVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.edu.xmu.javaee.core.model.Constants.*;

/**
 * 商铺有关API（需要登录）
 */

@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ShopController {

    private final ShopService shopService;    /**
     * 商户申请商铺
     * POST /shops
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PostMapping("")
    @Audit(departName = "shops")
    public ReturnObject createShops(@Validated @RequestBody ShopDto shopDto) {
        UserToken user = UserContext.getLoginUser();
        if (NOSHOP != user.getDepartId() || PLATFORM == user.getDepartId()) {
            throw new BusinessException(ReturnNo.SHOP_USER_HASSHOP, String.format(ReturnNo.SHOP_USER_HASSHOP.getMessage(), user.getId()));
        }        Shop shop = CloneFactory.copy(new Shop(), shopDto);
        shop.setConsignee(shopDto.getConsigneeInfo().getConsignee());
        shop.setAddress(shopDto.getConsigneeInfo().getAddress());
        shop.setMobile(shopDto.getConsigneeInfo().getMobile());
        shop.setRegionId(shopDto.getConsigneeInfo().getRegionId());
        shop.setFreeThreshold(0); // 由于该字段非空，而创建商户时并不可选（数据库中暂时没实现取一个默认值，因此在这里手动赋值）

        IdNameTypeVo ret = this.shopService.createShop(shop, user);
        return new ReturnObject(ReturnNo.CREATED, ret);
    }/**
     * 商户修改商铺信息
     * PUT /shops/{id}
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject updateShop(@PathVariable("id") Long id,
                                   @Validated @RequestBody ShopModifyDto vo) {
        UserToken user = UserContext.getLoginUser();
        log.debug("updateShop: id ={}", id);
        Shop shop = CloneFactory.copy(new Shop(), vo);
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
     * DELETE /shops/{id}
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @DeleteMapping("/{id}")
    @Audit(departName = "shops")
    public ReturnObject deleteShop(@PathVariable("id") Long id) {
        UserToken userToken = UserContext.getLoginUser();
        this.shopService.deleteShop(id, userToken);
        return new ReturnObject();
    }

    /**
     * 商户获得商铺信息
     * GET /shops/{id}
     *
     * @author WuTong
     * @task 2023-dgn1-007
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
     * 商户上线店铺
     * PUT /shops/{id}/online
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping("/{id}/online")
    @Audit(departName = "shops")
    public ReturnObject updateShopOnline(@PathVariable("id") Long id) {
        UserToken userToken = UserContext.getLoginUser();
        this.shopService.onlineShop(id, userToken);
        return new ReturnObject();
    }

    /**
     * 商户下线店铺
     * PUT /shops/{id}/offline
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PutMapping("/{id}/offline")
    @Audit(departName = "shops")
    public ReturnObject updateShopOffline(@PathVariable("id") Long id) {
        UserToken userToken = UserContext.getLoginUser();
        this.shopService.offlineShop(id, userToken);
        return new ReturnObject();
    }
}
