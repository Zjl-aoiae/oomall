//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.vo.AftersaleVo;
import cn.edu.xmu.oomall.aftersale.controller.vo.SimpleAftersaleVo;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商户售后单控制器
 */
@RestController
@RequestMapping(value = "/shops", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ShopController {

    private final AftersaleService aftersaleService;

    /**
     * 商户查看所有售后单
     */
    @GetMapping("/{id}/aftersales")
    public ReturnObject getAllAftersales(@PathVariable("id") Long id,
                                          @RequestParam(required = false) String beginTimeStr,
                                          @RequestParam(required = false) String endTimeStr,
                                          @RequestParam(required = false, defaultValue = "1") Integer page,
                                          @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) Byte type,
                                          @RequestParam(required = false) Byte state,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        PageDto<Aftersale> pageDto = aftersaleService.getAllAftersales(id, type, state, beginTimeStr, endTimeStr, page, pageSize, user);
        List<SimpleAftersaleVo> voList = pageDto.getList().stream()
                .map(SimpleAftersaleVo::new)
                .collect(Collectors.toList());
        return new ReturnObject(new PageDto<>(voList, pageDto.getPage(), pageDto.getPageSize()));
    }

    /**
     * 商户查询售后单详情
     */
    @GetMapping("/{shopId}/aftersales/{id}")
    public ReturnObject getAftersaleById(@PathVariable("shopId") Long shopId,
                                          @PathVariable("id") Long id,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        Aftersale aftersale = aftersaleService.getAftersaleByIdForShop(shopId, id, user);
        return new ReturnObject(new AftersaleVo(aftersale));
    }

    /**
     * 商家取消售后单
     */
    @DeleteMapping("/{shopId}/aftersales/{id}")
    @Audit(departName = "aftersales")
    public ReturnObject cancelAftersale(@PathVariable("shopId") Long shopId,
                                         @PathVariable("id") Long id,
                                         @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        aftersaleService.cancelAftersaleByShop(shopId, id, user);
        return new ReturnObject();
    }

    /**
     * 商户审核售后单
     */
    @PutMapping("/{shopId}/aftersales/{id}/confirm")
    @Audit(departName = "aftersales")
    public ReturnObject confirmAftersale(@PathVariable("shopId") Long shopId,
                                         @PathVariable("id") Long id,
                                         @Validated @RequestBody ConfirmAftersaleDto dto,
                                         @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        aftersaleService.confirmAftersale(shopId, id, dto, user);
        return new ReturnObject();
    }

    /**
     * 商户验收买家的退（换）货
     */
    @PutMapping("/{shopId}/aftersales/{id}/receive")
    @Audit(departName = "aftersales")
    public ReturnObject receiveAftersale(@PathVariable("shopId") Long shopId,
                                          @PathVariable("id") Long id,
                                          @Validated @RequestBody ReceiveAftersaleDto dto,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        aftersaleService.receiveAftersale(shopId, id, dto, user);
        return new ReturnObject();
    }

    /**
     * 商户查询售后的服务单信息
     */
    @GetMapping("/{shopId}/aftersales/{id}/services")
    public ReturnObject getAfterService(@PathVariable("shopId") Long shopId,
                                         @PathVariable("id") Long id,
                                         @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        Object service = aftersaleService.getAfterService(shopId, id, user);
        return new ReturnObject(service);
    }
}


