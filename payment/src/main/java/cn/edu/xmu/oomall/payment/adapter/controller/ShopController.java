//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.adapter.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.*;
import cn.edu.xmu.oomall.payment.adapter.controller.dto.AccountDto;
import cn.edu.xmu.oomall.payment.domain.bo.Account;
import cn.edu.xmu.oomall.payment.application.ChannelService;
import cn.edu.xmu.oomall.payment.application.PaymentService;
import cn.edu.xmu.oomall.payment.application.RefundService;
import cn.edu.xmu.oomall.payment.application.vo.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 管理人员的接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/shops/{shopId}", produces = "application/json;charset=UTF-8")
public class ShopController {

    private final static Logger logger = LoggerFactory.getLogger(ShopController.class);

    private final PaymentService paymentService;
    private final RefundService refundService;
    private final ChannelService channelService;

    /**
     *获得商铺所有的支付渠道
     */
    @Audit(departName = "shops")
    @GetMapping("/accounts")
    public ReturnObject retrieveAccount(@PathVariable Long shopId,
                                        @RequestParam(required = false, defaultValue = "1") Integer page,
                                        @RequestParam(required = false,defaultValue = "10") Integer pageSize) {
        PageInfo<FullAccountVo> accountList = this.channelService.retrieveAccount(shopId, page, pageSize);
        return new ReturnObject(accountList);
    }

    /**
     *签约支付渠道
     */
    @Audit(departName = "shops")
    @PostMapping("/channels/{id}/accounts")
    public ReturnObject createAccounts(@PathVariable("shopId") Long shopId,
                                       @PathVariable("id") Long id,
                                       @Validated @RequestBody AccountDto vo){
        Account newAccount = new Account();
        newAccount.setSubMchid(vo.getSubMchid());
        newAccount.setShopId(shopId);
        SimpleAccountVo account = this.channelService.createAccount(id, newAccount);
        return new ReturnObject(ReturnNo.CREATED, account);
    }

    /**
     * 获得商铺支付渠道
     */
    @GetMapping("/accounts/{id}")
    public ReturnObject findAccoutById(@PathVariable("shopId") Long shopId,
                                         @PathVariable("id") Long id){
        FullAccountVo account = this.channelService.findAccountById(shopId, id);
        return new ReturnObject(account);
    }

    /**
     *解约店铺的账户
     */
    @DeleteMapping("/accounts/{id}")
    @Audit(departName = "shops")
    public ReturnObject cancelAccount(@PathVariable("shopId") Long shopId,
                                       @PathVariable("id") Long id){
        this.channelService.cancelAccount(shopId, id);
        return new ReturnObject();
    }

    /**
     *修改收款账号为有效
     */
    @Audit(departName = "shops")
    @PutMapping("/accounts/{id}/valid")
    public ReturnObject validAccount(@PathVariable("shopId") Long shopId,
                                               @PathVariable("id") Long id) {
        this.channelService.validAccount(shopId, id);
        return new ReturnObject();
    }

    /**
     *修改支付渠道为无效
     */
    @Audit(departName = "shops")
    @PutMapping("/accounts/{id}/invalid")
    public ReturnObject invalidAccount(@PathVariable("shopId") Long shopId,
                                                 @PathVariable("id") Long id) {
        this.channelService.invalidAccount(shopId, id);
        return new ReturnObject();
    }

    /**
     * 查询退款单
     */
    @GetMapping("/refund/{id}")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject findRefundById(@PathVariable Long shopId, @PathVariable Long id) {
        RefundTransVo trans= this.refundService.findRefundById(shopId, id);
        return new ReturnObject(trans);
    }

    @GetMapping("/payments/{id}")
    @Audit(departName = "shops")
    public ReturnObject getPayment(@PathVariable Long shopId, @PathVariable Long id) {
        PayTransVo payTrans = this.paymentService.findPayment(shopId, id);
        return new ReturnObject(payTrans);
    }

    /**
     * 查询退款信息
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    @GetMapping("/channels/{id}/refunds")
    @Audit(departName = "shops")
    public ReturnObject retrieveRefunds(@PathVariable Long shopId,
                                        @PathVariable Long id,
                                        @RequestParam(required = false) String transNo,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant beginTime,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endTime,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(required = false,defaultValue = "1") Integer page,
                                        @RequestParam(required = false,defaultValue = "10") Integer pageSize){

        PageInfo<SimpleRefundVo> trans = this.refundService.retrieveRefunds(shopId, id, transNo, beginTime, endTime, status, page, pageSize);
        return new ReturnObject(trans);
    }

    /**
     * modified By ych
     * task 2023-dgn1-004
     */
    @GetMapping("/channels/{id}/payments")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject retrievePayments(@PathVariable Long shopId,
                                         @PathVariable Long id,
                                         @RequestParam(required = false) String transNo,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beginTime,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                                         @RequestParam(required = false) Integer status,
                                         @RequestParam(required = false, defaultValue = "1") Integer page,
                                         @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        ZoneId userZoneId = LocaleContextHolder.getTimeZone().toZoneId();

        Instant beginInstant = (beginTime != null) ? beginTime.atZone(userZoneId).toInstant() : null;
        Instant endInstant = (endTime != null) ? endTime.atZone(userZoneId).toInstant() : null;
        //删去关于时间的判断 上层会赋值
        PageInfo<SimpleTransVo> payTrans = this.paymentService.retrievePayments(shopId, id, transNo, beginInstant, endInstant, status, page, pageSize);
        return new ReturnObject(payTrans);
    }

}
