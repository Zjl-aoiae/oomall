//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.aftersale.controller.dto.CreateAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ModifyAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.vo.AftersaleVo;
import cn.edu.xmu.oomall.aftersale.controller.vo.SimpleAftersaleVo;
import cn.edu.xmu.oomall.aftersale.controller.vo.StateVo;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 顾客售后单控制器
 */
@RestController
@RequestMapping(produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final AftersaleService aftersaleService;

    /**
     * 获得售后单的所有状态
     */
    @GetMapping("/aftersales/states")
    public ReturnObject getStates() {
        List<StateVo> states = aftersaleService.getStates();
        return new ReturnObject(states);
    }

    /**
     * 顾客提交售后单
     */
    @PostMapping("/orderitems/{id}/aftersales")
    @Audit(departName = "aftersales")
    public ReturnObject createAftersale(@PathVariable("id") Long id,
                                        @Validated @RequestBody CreateAftersaleDto dto,
                                        @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        Aftersale aftersale = aftersaleService.createAftersale(id, dto, user);
        return new ReturnObject(ReturnNo.CREATED, new SimpleAftersaleVo(aftersale));
    }

    /**
     * 顾客查询所有的可申请售后的订单明细
     */
    @GetMapping("/aftersales-orderitems")
    public ReturnObject queryAllReturnOrder(@RequestParam(required = false, defaultValue = "1") Integer page,
                                            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                            @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        PageDto<Object> pageDto = aftersaleService.queryAllReturnOrder(page, pageSize, user);
        return new ReturnObject(pageDto);
    }

    /**
     * 顾客查询所有的售后单列表
     */
    @GetMapping("/aftersales")
    public ReturnObject getAftersales(@RequestParam(required = false, defaultValue = "1") Integer page,
                                       @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) Byte state,
                                       @RequestParam(required = false) Byte type,
                                       @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        PageDto<Aftersale> pageDto = aftersaleService.getAftersales(page, pageSize, state, type, user);
        List<SimpleAftersaleVo> voList = pageDto.getList().stream()
                .map(SimpleAftersaleVo::new)
                .collect(Collectors.toList());
        return new ReturnObject(new PageDto<>(voList, page, pageSize));
    }

    /**
     * 顾客查询售后单详情
     */
    @GetMapping("/aftersales/{id}")
    public ReturnObject getAftersaleById(@PathVariable("id") Long id,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        Aftersale aftersale = aftersaleService.getAftersaleById(id, user);
        return new ReturnObject(new AftersaleVo(aftersale));
    }

    /**
     * 顾客修改售后单信息
     */
    @PutMapping("/aftersales/{id}")
    @Audit(departName = "aftersales")
    public ReturnObject modifyAftersale(@PathVariable("id") Long id,
                                        @Validated @RequestBody ModifyAftersaleDto dto,
                                        @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        aftersaleService.modifyAftersale(id, dto, user);
        return new ReturnObject();
    }

    /**
     * 顾客取消售后单
     */
    @DeleteMapping("/aftersales/{id}")
    @Audit(departName = "aftersales")
    public ReturnObject cancelAftersale(@PathVariable("id") Long id,
                                        @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        aftersaleService.cancelAftersale(id, user);
        return new ReturnObject();
    }

    /**
     * 通过售后单id查询售后轨迹
     */
    @GetMapping("/aftersales/{id}/history")
    public ReturnObject getAllHistory(@PathVariable("id") Long id,
                                      @RequestParam(required = false, defaultValue = "1") Integer page,
                                      @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                      @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        PageDto<cn.edu.xmu.oomall.aftersale.dao.bo.History> pageDto = aftersaleService.getAllHistory(id, page, pageSize, user);
        List<cn.edu.xmu.oomall.aftersale.controller.vo.HistoryVo> voList = pageDto.getList().stream()
                .map(cn.edu.xmu.oomall.aftersale.controller.vo.HistoryVo::new)
                .collect(Collectors.toList());
        return new ReturnObject(new PageDto<>(voList, page, pageSize));
    }
}


