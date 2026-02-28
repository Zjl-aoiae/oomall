//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.adapter.controller;

import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.StatusVo;
import cn.edu.xmu.oomall.payment.adapter.controller.dto.AlipayNotifyDto;
import cn.edu.xmu.oomall.payment.adapter.controller.dto.WepayNotifyDto;
import cn.edu.xmu.oomall.payment.application.vo.FullAccountVo;
import cn.edu.xmu.oomall.payment.domain.bo.*;
import cn.edu.xmu.oomall.payment.domain.channel.WePayAdaptor;
import cn.edu.xmu.oomall.payment.application.ChannelService;
import cn.edu.xmu.oomall.payment.application.PaymentService;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final ChannelService channelService;
    private final PaymentService paymentService;
    private final MessageSource messageSource;

    @GetMapping("/refunds/states")
    public ReturnObject getRefundState() {
        return new ReturnObject(RefundTrans.STATUSNAMES.keySet().stream()
                .map(key -> StatusVo.builder().code(key)
                        .name(this.messageSource.getMessage(RefundTrans.STATUSNAMES.get(key), null, LocaleContextHolder.getLocale())).build())
                .collect(Collectors.toList()));
    }

    @GetMapping("/payments/states")
    public ReturnObject getPaymentState() {
        return new ReturnObject(PayTrans.STATUSNAMES.keySet().stream()
                .map(key -> StatusVo.builder().code(key)
                        .name(this.messageSource.getMessage(PayTrans.STATUSNAMES.get(key), null, LocaleContextHolder.getLocale())).build())
                .collect(Collectors.toList()));
    }

    @GetMapping("/channels/states")
    public  ReturnObject getChannelState(){
        return new ReturnObject(Channel.STATUSNAMES.keySet().stream()
                .map(key -> StatusVo.builder().code(key)
                        .name(this.messageSource.getMessage(Channel.STATUSNAMES.get(key), null, LocaleContextHolder.getLocale())).build())
                .collect(Collectors.toList()));
    }

    @GetMapping("/accounts/states")
    public  ReturnObject getAccountState(){
        return new ReturnObject(Account.STATUSNAMES.keySet().stream()
                .map(key -> StatusVo.builder().code(key)
                        .name(this.messageSource.getMessage(Account.STATUSNAMES.get(key), null, LocaleContextHolder.getLocale())).build())
                .collect(Collectors.toList()));
    }

    /**
     *顾客获得商户的收款账号
     */
    @GetMapping("/accounts")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject getChannels(@RequestParam Long shopId,
                                        @RequestParam(required = false,defaultValue = "1") Integer page,
                                        @RequestParam(required = false,defaultValue = "10") Integer pageSize) {
        PageInfo<FullAccountVo> channels = this.channelService.retrieveValidAccount(shopId, page, pageSize);
        return new ReturnObject(channels);
    }

    /**
     * https://opendocs.alipay.com/open-v3/05w4ku?pathHash=af025e20
     * @param dto
     * @return
     */

    @PostMapping("/notify/payments/alipay")
    public ReturnObject alipayNotify(@Validated @RequestBody AlipayNotifyDto dto) {
        PayTrans payTrans = new PayTrans();
        String status = dto.getTradeStatus();
        if(status.equals("TRADE_SUCCESS")) {
            payTrans.setStatus(PayTrans.SUCCESS);
        } else if(status.equals("TRADE_CLOSED")) {
            payTrans.setStatus(PayTrans.FAIL);
        } else {
            return new ReturnObject();
        }
        payTrans.setOutNo(dto.getOutTradeNo());
        payTrans.setTransNo(dto.getTradeNo());
        payTrans.setSuccessTime(dto.getGmtPayment());
        payTrans.setAmount(dto.getReceiptAmount());

        this.paymentService.updatePaymentByOutNo(payTrans);
        return new ReturnObject();

    }


    /**
     * https://pay.weixin.qq.com/wiki/doc/apiv3_partner/apis/chapter4_1_5.shtml
     * @param dto
     * @return
     * modified By ych
     * * task 2023-dgn1-004
     */
    @PostMapping("/notify/payments/wepay")
    public ReturnObject wepayNotify(@Validated @RequestBody WepayNotifyDto dto) {
        PayTrans payTrans = new PayTrans();
        Byte status = WePayAdaptor.PayStatusMap.get(dto.getResource().getTradeState());
        if (Objects.nonNull(status)) { //.equal改成!=
            payTrans.setStatus(status);
            payTrans.setOutNo(dto.getResource().getOutTradeNo());
            payTrans.setTransNo(dto.getResource().getTransactionId());
            payTrans.setSuccessTime(dto.getResource().getSuccessTime());
            payTrans.setAmount(dto.getResource().getAmount().getTotal());
            this.paymentService.updatePaymentByOutNo(payTrans);
        }
        return new ReturnObject();
    }
}
