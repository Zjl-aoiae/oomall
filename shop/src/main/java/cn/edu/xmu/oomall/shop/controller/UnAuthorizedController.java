//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.StatusDto;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import cn.edu.xmu.oomall.shop.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 无需登录的商铺API
 */
@RestController
@RequestMapping(produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class UnAuthorizedController {
    private final ShopService shopService;
    private final MessageSource messageSource;

    /**
     * 获得店铺的所有状态
     * GET /shops/states
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/shops/states")
    public ReturnObject retrieveShopStates() {
        List<StatusDto> dtoList = this.shopService.retrieveShopStates();
        dtoList.forEach(dto -> {
            String nameKey = dto.getName();
            String name = messageSource.getMessage(nameKey, null, LocaleContextHolder.getLocale());
            dto.setName(name);
        });
        return new ReturnObject(ReturnNo.OK, dtoList);
    }

    /**
     * 顾客查询商铺信息(只返回上线和下线状态的商铺)
     * GET /shops
     *
     * @author WuTong
     * @task 2023-dgn1-007
     */
    @GetMapping("/shops")
    public ReturnObject retrieveShops(@RequestParam(required = false) String name,
                                      @RequestParam(required = false, defaultValue = "1") Integer page,
                                      @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<Shop> ret = this.shopService.findShopByName(name, page, pageSize);
        return new ReturnObject(new PageDto<>(ret.stream()
                .map(bo -> IdNameTypeVo.builder().id(bo.getId()).name(bo.getName()).build())
                .collect(Collectors.toList()), page, pageSize));
    }
}
