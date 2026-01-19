//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.payment.application.vo.RefundTransVo;
import cn.edu.xmu.oomall.payment.application.vo.SimpleRefundVo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.oomall.payment.model.PaymentReturnNo;
import cn.edu.xmu.oomall.payment.domain.*;
import cn.edu.xmu.oomall.payment.domain.bo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import cn.edu.xmu.javaee.core.model.UserToken;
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

        // 检查数据一致性：如果退款状态为SUCCESS但outNo为null，无法与支付渠道数据比较
        if (RefundTrans.SUCCESS.equals(trans.getStatus()) && Objects.isNull(trans.getOutNo())) {
        throw new BusinessException(ReturnNo.INCONSISTENT_DATA);
    }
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
    public PageInfo<SimpleRefundVo> retrieveRefunds(Long shopId, Long channelId, String transNo, LocalDateTime beginTime, LocalDateTime endTime, Integer statusInteger, Integer page, Integer pageSize) {
        Byte status = null;
        PageInfo<RefundTrans>  refundTrans = null;
        if (Objects.nonNull(statusInteger)){
            status = statusInteger.byteValue();
        }
        // Convert LocalDateTime to Instant for repository calls
        Instant beginInstant = Objects.nonNull(beginTime) ? beginTime.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant() : null;
        Instant endInstant = Objects.nonNull(endTime) ? endTime.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant() : null;
        
        if (PLATFORM.equals(shopId)){
            refundTrans = this.refundTransRepository.retrieveByChannelIdAndTransNo(channelId, transNo, beginInstant, endInstant, status, page, pageSize);
        }else {
            List<Long> accounts = this.accountRepository.retrieveByChannelId(channelId, 1, MAX_RETURN).stream().filter(account -> account.getShopId().equals(shopId)).map(Account::getId).collect(Collectors.toList());
            if(accounts.isEmpty()){
                String[] args = new String[]{channelId.toString()};
                throw new BusinessException(PaymentReturnNo.CHANNEL_INVALID, JacksonUtil.toJson(args));
            }
            refundTrans = this.refundTransRepository.retrieveByAccountIdAndTransNo(accounts, transNo, beginInstant, endInstant, status, page, pageSize);
        }
        return transferToPageInfoData(refundTrans, (o) -> CloneFactory.copy(new SimpleRefundVo(), o));
    }

    /**
     * 调账
     * @param shopId
     * @param id
     * @param user
     */
    public void adjustRefund(Long shopId, Long id, UserToken user){
        RefundTrans refundTrans = this.refundTransRepository.findById(shopId, id);
        refundTrans.adjust(user);
    }

}
