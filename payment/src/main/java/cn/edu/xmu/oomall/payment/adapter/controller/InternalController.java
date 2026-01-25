//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.adapter.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.payment.application.vo.RefundTransVo;
import cn.edu.xmu.oomall.payment.adapter.controller.dto.PayTransDto;
import cn.edu.xmu.oomall.payment.adapter.controller.dto.RefundTransDto;
import cn.edu.xmu.oomall.payment.domain.bo.PayTrans;
import cn.edu.xmu.oomall.payment.domain.bo.RefundTrans;
import cn.edu.xmu.oomall.payment.domain.channel.vo.PostPayTransAdaptorVo;
import cn.edu.xmu.oomall.payment.application.PaymentService;
import cn.edu.xmu.oomall.payment.application.RefundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 内部的接口
 */
@RestController
@RequestMapping(value = "/internal", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class InternalController {

    private final PaymentService paymentService;
    private final RefundService refundService;
    private final MessageSource messageSource;

    /**
     * modified by ych
     * task 2023-dgn1-004
     * @param id
     * @param payTransDto
     * @param user
     * @return
     */
    @PostMapping("/accounts/{id}/payments")
    @Audit(departName = "shops")
    public ReturnObject createPayment(@PathVariable Long id, @Validated @RequestBody PayTransDto payTransDto, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        log.debug("createPayment: orderPayVo = {}", payTransDto);
        // 兼容 timeBegin 为空的请求体
        var timeBegin = payTransDto.getTimeBegin() == null ? LocalDateTime.now() : payTransDto.getTimeBegin();
        var timeExpire = payTransDto.getTimeExpire() == null ? timeBegin.plusMinutes(30) : payTransDto.getTimeExpire();
        if (timeExpire.isBefore(timeBegin)){
            throw new BusinessException(ReturnNo.FIELD_NOTVALID,
                    this.messageSource.getMessage("Exp.EARLYENDTIME", null, LocaleContextHolder.getLocale()));
        }

        PayTrans payTrans = CloneFactory.copy(new PayTrans(), payTransDto);
        payTrans.setTimeBegin(timeBegin.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant());
        payTrans.setTimeExpire(timeExpire.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant());

        payTrans.setAccountId(id);
        PostPayTransAdaptorVo vo =  this.paymentService.createPayment(payTrans);
        return new ReturnObject(ReturnNo.OK, vo);
    }

    @PostMapping("/shops/{shopId}/payments/{id}/refunds")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject createRefund(@PathVariable Long shopId, @PathVariable Long id, @Validated @RequestBody(required = true) RefundTransDto vo, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        log.debug("createRefund: shopId = {}, id = {}, vo = {}",shopId, id, vo);
        RefundTransVo refundTransVo = this.refundService.createRefund(shopId, id, vo.getAmount());
        return new ReturnObject(ReturnNo.CREATED, refundTransVo);
    }

    @GetMapping("/shops/{shopId}/channels/{id}/refund")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject findRefunds(@PathVariable Long shopId,
                                    @PathVariable Long id,
                                    @RequestParam(required = false) String transNo,
                                    @RequestParam(required = false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime beginTime,
                                    @RequestParam(required = false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
                                    @RequestParam(required = false) Integer status,
                                    @RequestParam(required = false, defaultValue = "1") Integer page,
                                    @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        return new ReturnObject(
                this.refundService.retrieveRefunds(
                        shopId,
                        id,
                        transNo,
                        Objects.isNull(beginTime) ? null : beginTime.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant(),
                        Objects.isNull(endTime) ? null : endTime.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant(),
                        status,
                        page,
                        pageSize));
    }



    @DeleteMapping("/shops/{shopId}/payments/{id}")
    @Audit(departName = "shops")
    public ReturnObject cancelPayment(@PathVariable Long shopId, @PathVariable Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        this.paymentService.cancelPayment(shopId, id, user);
        return new ReturnObject();
    }
}
