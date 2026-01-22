//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.adapter.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.UserContext;
import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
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
        if (payTransDto.getTimeExpire().isBefore(payTransDto.getTimeBegin())){
            throw new BusinessException(ReturnNo.FIELD_NOTVALID,
                    this.messageSource.getMessage("Exp.EARLYENDTIME", null, LocaleContextHolder.getLocale()));
        }

        PayTrans payTrans = CloneFactory.copy(new PayTrans(), payTransDto);

        payTrans.setAccountId(id);
        PostPayTransAdaptorVo vo =  this.paymentService.createPayment(payTrans);
        return new ReturnObject(ReturnNo.CREATED, vo);
    }

    @PostMapping("/shops/{shopId}/payments/{id}/refunds")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject createRefund(@PathVariable Long shopId, @PathVariable Long id, @Validated @RequestBody(required = true) RefundTransDto vo, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        UserToken currentUser = (user != null) ? user : UserContext.getLoginUser();
        if (currentUser != null && currentUser.getDepartId() != null && !PLATFORM.equals(currentUser.getDepartId()) && !shopId.equals(currentUser.getDepartId())){
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE);
        }
        RefundTransVo refundTransVo = this.refundService.createRefund(shopId, id, vo.getAmount());
        return new ReturnObject(ReturnNo.CREATED, refundTransVo);
    }

    @GetMapping("/shops/{shopId}/refunds/{id}")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject findRefundById(@PathVariable Long shopId, @PathVariable Long id) {
        RefundTransVo refundTrans = this.refundService.findRefundById(shopId, id);
        return new ReturnObject(refundTrans);
    }



    @DeleteMapping("/shops/{shopId}/payments/{id}")
    @Audit(departName = "shops")
    public ReturnObject cancelPayment(@PathVariable Long shopId, @PathVariable Long id, @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        this.paymentService.cancelPayment(shopId, id, user);
        return new ReturnObject();
    }
}
