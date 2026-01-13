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
 * 商铺商户主操作有关API
 */

@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ShopController {

    private final ShopService shopService;
    private final MessageSource messageSource;

    /**
     * 商户申请商铺
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @PostMapping("")
    @Audit(departName = "shops")
    public ReturnObject createShops(@Validated @RequestBody ShopDto shopDto, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        if(NOSHOP != UserContext.getLoginUser().getDepartId() || PLATFORM == UserContext.getLoginUser().getDepartId()) {
            String[] args = new String[] {UserContext.getLoginUser().getDepartId().toString()};
            throw new BusinessException(ShopReturnNo.SHOP_USER_HASSHOP, JacksonUtil.toJson(args));
        }
        Shop shop = new Shop();
        shop.setName(shopDto.getName());
        shop.setConsignee(shopDto.getConsignee().getName());
        shop.setAddress(shopDto.getConsignee().getAddress());
        shop.setMobile(shopDto.getConsignee().getMobile());
        shop.setRegionId(shopDto.getConsignee().getRegionId());
        shop.setFreeThreshold(0); // 由于该字段非空，而创建商户时并不可选（数据库中暂时没实现取一个默认值，因此在这里手动赋值）

        IdNameTypeVo ret = this.shopService.createShop(shop, UserContext.getLoginUser());
        return new ReturnObject(ReturnNo.CREATED, ret);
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
        validateShopPermission(id);
        log.debug("updateShop: id ={}", id);
        //Shop shop = CloneFactory.copy(new Shop(), vo);
        Shop shop=new Shop();
        shop.setConsignee(vo.getConsignee().getName());
        shop.setAddress(vo.getConsignee().getAddress());
        shop.setMobile(vo.getConsignee().getMobile());
        shop.setRegionId(vo.getConsignee().getRegionId());
        shop.setId(id);

        this.shopService.updateShop(shop, UserContext.getLoginUser());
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
        validateShopPermission(id);
        log.debug("findShopById: id = {}", id);
        ShopVo shop = shopService.findShopById(id);
        log.debug("findShopById: shop = {}", shop);
        return new ReturnObject(shop);
    }

    /**
     * 验证商户权限
     * @param shopId 被操作的商铺对象id
     */
    private void validateShopPermission(Long shopId){
        UserToken user=UserContext.getLoginUser();
        Long did=user.getDepartId();
        if (!did.equals(shopId)) {
            String[] args = new String[] {"${Shop.name}", shopId.toString(), did.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
        }
    }

}
