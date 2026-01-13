//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.*;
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

import static cn.edu.xmu.javaee.core.model.Constants.NOSHOP;
import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 * 商铺无权限控制API
 */

@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class UnAuthorizedController {

    private final ShopService shopService;
    private final MessageSource messageSource;
    /**
     * 获得店铺的所有状态
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/states")
    public ReturnObject retrieveShopStates() {
        List<StatusDto> statusList = Shop.STATUSNAMES.keySet().stream()
                .map(key -> {
                    String i18nKey = Shop.STATUSNAMES.get(key);
                    String localizedName = messageSource.getMessage(
                            i18nKey,
                            null,
                            LocaleContextHolder.getLocale()
                    );
                    return new StatusDto(key, localizedName);
                })
                .collect(Collectors.toList());

        return new ReturnObject(ReturnNo.OK, statusList);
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

}
