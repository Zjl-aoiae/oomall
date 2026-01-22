//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.payment.application.vo.PayTransVo;
import cn.edu.xmu.oomall.payment.application.vo.SimpleTransVo;
import cn.edu.xmu.oomall.payment.domain.ChannelRepository;
import cn.edu.xmu.oomall.payment.domain.PayTransRepostory;
import cn.edu.xmu.oomall.payment.domain.AccountRepository;
import cn.edu.xmu.oomall.payment.domain.bo.PayTrans;
import cn.edu.xmu.oomall.payment.domain.bo.Account;
import cn.edu.xmu.oomall.payment.domain.channel.vo.PostPayTransAdaptorVo;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.*;
import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfoData;
/**
 * @author ych
 * task 2023-dgn1-004
 *
 * @modified by Chihua Ying
 * 2023-12-30
 * 增加 retrievePayments 的相关异常判断
 */

/**
 * 支付的服务
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final AccountRepository accountRepository;
    private final PayTransRepostory payTransRepostory;
    private final ChannelRepository channelRepository;
    private final PayAdaptorFactory payAdaptorFactory;

    /**
     * 创建一个支付交易
     * @param  payTrans 支付交易值对象
     * @return 支付交易对象
     * @author Ming Qiu
     * <p>
     * date: 2022-11-01 19:18
     */
    public PostPayTransAdaptorVo createPayment(PayTrans payTrans) throws BusinessException {
        Account account = this.accountRepository.findById(PLATFORM, payTrans.getAccountId());
        log.debug("createPayment: shop = {}", account);
        return account.createPayment(payTrans);
    }

    /**
     * modified By ych
     * Task 2023-dgn1-004
     * 查询支付交易
     * @param shopId 商铺id
     * @param channelId 支付渠道id
     * @param transNo 支付交易号
     * @param beginTime 交易起时间
     * @param endTime 交易止时间
     * @param status 状态
     * @param page 页
     * @param pageSize 每页数目
     * @return
     */
    public PageInfo<SimpleTransVo> retrievePayments(Long shopId, Long channelId, String transNo, LocalDateTime beginTime, LocalDateTime endTime, Integer status, Integer page, Integer pageSize){
        this.channelRepository.findById(channelId);
        PageInfo<PayTrans> payTrans;
        if (PLATFORM.equals(shopId)){
            payTrans =  this.payTransRepostory.retrieveByChannelId(channelId, transNo, status, beginTime, endTime, page, pageSize);
        } else {
            List<Long> accounts = this.accountRepository.retrieveByChannelId(channelId, 1, MAX_RETURN).stream().filter(account -> account.getShopId().equals(shopId)).map(Account::getId).collect(Collectors.toList());
            if(accounts.isEmpty()){
                String[] args = new String[]{"${Channel.name}", channelId.toString()};
                throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
            }
            payTrans = this.payTransRepostory.retrieveByAccountId(accounts, transNo, status, beginTime, endTime, page, pageSize);
        }
        return transferToPageInfoData(payTrans,
                (o) ->CloneFactory.copy(new SimpleTransVo(), o));
    }

    /**
     * 用outNo更新PayTrans对象
     * @param payTrans 更新值
     */
    public void updatePaymentByOutNo(PayTrans payTrans){

        Optional<PayTrans> updatePayTrans = this.payTransRepostory.findByOutNo(payTrans.getOutNo());
        updatePayTrans.ifPresent(o -> {
            payTrans.setId(o.getId());
            this.payTransRepostory.update(payTrans);
        });
    }



    /**
     * modified By ych
     * task 2023-dgn1-004
     * 查询支付
     * @param shopId 商铺id
     * @param id 支付id
     * @return
     */
    public PayTransVo findPayment(Long shopId, Long id){
        PayTrans trans = this.payTransRepostory.findById(shopId, id);
        // 查询支付渠道比较金额
        if (PayTrans.SUCCESS.equals(trans.getStatus()) && Objects.nonNull(trans.getOutNo())) {
            try {
                Account account = this.accountRepository.findById(PLATFORM, trans.getAccountId());
                var payAdaptor = this.payAdaptorFactory.createPayAdaptor(account.getChannel());
                PayTrans channelTrans = payAdaptor.returnOrderByOutNo(account, trans.getOutNo());
                // 检查金额一致
                if (Objects.nonNull(channelTrans) && Objects.nonNull(channelTrans.getAmount()) 
                    && !channelTrans.getAmount().equals(trans.getAmount())) {
                    // 不一致，设置为错账
                    trans.setStatus(PayTrans.WRONG);
                    PayTrans updateTrans = new PayTrans();
                    updateTrans.setId(trans.getId());
                    updateTrans.setStatus(PayTrans.WRONG);
                    this.payTransRepostory.update(updateTrans);
                }
            } catch (Exception e) {
                // If channel query fails, just return the database record
                log.warn("Failed to query payment channel for payment id={}: {}", id, e.getMessage());
            }
        }
        return CloneFactory.copy(new PayTransVo(), trans);
    }


    /**
     * 取消支付
     * @param shopId 商铺id
     * @param id 支付id
     * @param user 操作者
     */
    public void cancelPayment(Long shopId, Long id, UserToken user){
        PayTrans payTrans = this.payTransRepostory.findById(shopId, id);
        payTrans.cancel(user);
    }

    /**
     * 调账
     * @param shopId
     * @param id
     * @param user
     */
    public void adjustPayment(Long shopId, Long id, UserToken user){
        PayTrans payTrans = this.payTransRepostory.findById(shopId, id);
        payTrans.adjust(user);
    }
}
