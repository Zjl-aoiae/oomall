//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.payment.application.vo.RefundTransVo;
import cn.edu.xmu.oomall.payment.application.vo.SimpleRefundVo;
import cn.edu.xmu.oomall.payment.domain.*;
import cn.edu.xmu.oomall.payment.domain.bo.*;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptor;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.model.PaymentReturnNo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.*;
import static cn.edu.xmu.javaee.core.util.Common.transferToPageInfoData;

/**
 * 退款服务
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class RefundService {

    private final AccountRepository accountRepository;
    private final PayTransRepostory payTransRepostory;
    private final PayAdaptorFactory payAdaptorFactory;
    private final RefundTransRepository refundTransRepository;

    /**
     * 退款
     * @author Ming Qiu
     * date: 2022-11-12 19:58
     * @param shopId 商铺id
     * @param payId 支付id
     * @param amount 退款金额
     * @return
     */
    public RefundTransVo createRefund(Long shopId, Long payId, Long amount) {
        //获得支付交易
        PayTrans payTrans = this.payTransRepostory.findById(shopId, payId);
        log.debug("createRefund: payTrans = {}",payTrans);
        RefundTrans trans = payTrans.refund(amount);
        return CloneFactory.copy(new RefundTransVo(), trans);
    }

    /**
     * 根据id返回退款对象
     * @author Ming Qiu
     * <p>
     * date: 2022-11-12 21:12
     * @param shopId
     * @param id
     * @return
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    public RefundTransVo findRefundById(Long shopId, Long id) {

        RefundTrans trans = this.refundTransRepository.findById(shopId, id);
        return CloneFactory.copy(new RefundTransVo(), trans);
    }

    /**
     *
     * 查询支付的所有退款单
     * @author Ming Qiu
     * <p>
     * date: 2022-11-12 21:06
     * @param shopId 商铺id
     * @param channelId 支付渠道id
     * @param page 页
     * @param pageSize 每页数目
     * @return 退款交易对象
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    public PageInfo<SimpleRefundVo> retrieveRefunds(Long shopId, Long channelId, String transNo, Instant beginTime, Instant endTime, Integer statusInteger, Integer page, Integer pageSize) {
        Byte status = null;
        PageInfo<RefundTrans>  refundTrans = null;
        if (Objects.nonNull(statusInteger)){
            status = statusInteger.byteValue();
        }
        if (PLATFORM.equals(shopId)){
            refundTrans = this.refundTransRepository.retrieveByChannelIdAndTransNo(channelId, transNo, beginTime, endTime, status, page, pageSize);
        }else {
            List<Long> accounts = this.accountRepository.retrieveByChannelId(channelId, 1, MAX_RETURN).stream().map(Account::getId).collect(Collectors.toList());
            // 如果找不到任何账户，说明 channelId 无效
            if (accounts.isEmpty()) {
                throw new BusinessException(PaymentReturnNo.CHANNEL_INVALID, "");
            }
            refundTrans = this.refundTransRepository.retrieveByAccountIdAndTransNo(accounts, transNo, beginTime, endTime, status, page, pageSize);
        }
        return transferToPageInfoData(refundTrans, (o) -> CloneFactory.copy(new SimpleRefundVo(), o));
    }

    /**
     * 验证退款数据与支付网关的一致性
     * 
     * @param shopId 商铺ID
     * @param refundId 退款交易ID
     * @throws BusinessException 当数据不一致时抛出异常，错误码为 ReturnNo.INCONSISTENT_DATA
     */
    
    public void checkRefundConsistency(Long shopId, Long refundId) {
        RefundTrans trans = this.refundTransRepository.findById(shopId, refundId);
        
        trans.setAccountRepository(this.accountRepository);
        trans.setPayTransRepostory(this.payTransRepostory); 
        Account account = trans.getAccount();
        PayTrans payTrans = trans.getPayTrans();

        PayAdaptor payAdaptor = this.payAdaptorFactory.createPayAdaptor(account.getChannel());
        RefundTrans gatewayTrans = payAdaptor.returnRefund(account, payTrans.getOutNo());
        
        if (Objects.isNull(gatewayTrans.getOutNo()) || 
            !gatewayTrans.getOutNo().equals(trans.getOutNo()) || 
            !gatewayTrans.getAmount().equals(trans.getAmount())) {
            throw new BusinessException(ReturnNo.INCONSISTENT_DATA, "");
        }
    }
}
