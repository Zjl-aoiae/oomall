//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain.bo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.model.PageInfo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.payment.domain.PayTransRepostory;
import cn.edu.xmu.oomall.payment.domain.RefundTransRepository;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptor;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.domain.channel.vo.PostRefundAdaptorVo;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.PayTransPo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

import static cn.edu.xmu.javaee.core.model.Constants.MAX_RETURN;

/**
 * 支付交易
 */
@ToString(callSuper = true, doNotUseGetters = true)
@EqualsAndHashCode(callSuper = true)
@CopyFrom({PayTransPo.class})
@CopyNotNullTo({PayTransPo.class})
@Slf4j
public class PayTrans extends Transaction{

    /**
     * 未支付
     */
    @JsonIgnore
    public static final Byte NEW = 0;
    /**
     * 已支付
     */
    @JsonIgnore
    public static final Byte SUCCESS = 1;
    /**
     * 错账
     */
    @JsonIgnore
    public static final Byte WRONG = 3;
    /**
     * 支付失败
     */
    @JsonIgnore
    public static final Byte FAIL = 4;
    /**
     * 取消
     */
    @JsonIgnore
    public static final Byte CANCEL = 5;

    /**
     * 状态和名称的对应
     */
    public static final Map<Byte, String> STATUSNAMES = new HashMap(){
        {
            put(NEW, "PayTrans.NEW");
            put(SUCCESS, "PayTrans.SUCCESS");
            put(WRONG, "PayTrans.WRONG");
            put(FAIL, "PayTrans.FAIL");
            put(CANCEL, "PayTrans.CANCEL");
        }
    };

    protected Map<Byte, Set<Byte>> getTransition(){
        return toStatus;
    };

    /**
     * 允许的状态迁移
     */
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<>(){
        {
            put(NEW, new HashSet<>(){
                {
                    add(FAIL);
                    add(CANCEL);
                    add(SUCCESS);
                    add(WRONG);
                }
            });
            put(WRONG, new HashSet<>(){
                {
                    add(SUCCESS);
                }
            });
        }
    };

    public PayTrans(){
        super();
    }

    /**
     * 是否允许状态迁移
     * @author Ming Qiu
     * <p>
     * date: 2022-11-13 0:25
     * @param status
     * @return
     */
    public boolean allowStatus(Byte status){
        boolean ret = false;

        if (Objects.nonNull(status) && Objects.nonNull(this.status)){
            Set<Byte> allowStatusSet = toStatus.get(this.status);
            if (Objects.nonNull(allowStatusSet)) {
                ret = allowStatusSet.contains(status);
            }
        }
        return ret;
    }

    @ToString.Exclude
    @JsonIgnore
    private PayAdaptor payAdaptor;

    /**
     * modified by ych
     * task 2023-dgn1-004
     */
    public void setPayAdaptor(PayAdaptorFactory factory){
        this.payAdaptor = factory.createPayAdaptor(this.getChannel());
    }


    @ToString.Exclude
    @JsonIgnore
    @Setter
    private PayTransRepostory payTransRepostory;


    /**
     * 获得当前状态名称
     * @author Ming Qiu
     * <p>
     * date: 2022-11-13 0:43
     * @return
     */
    public String getStatusName(){
        return STATUSNAMES.get(this.status);
    }

    /**
     * 退款
     * @param amount 退款金额
     * @return
     */
    public RefundTrans refund(Long amount){

        //创建退款交易
        RefundTrans trans = new RefundTrans(this, amount);
        RefundTrans newTrans = this.refundTransRepository.insert(trans);
        //获得完整的bo对象
        RefundTrans refundTrans = this.refundTransRepository.findById(trans.getShopId(), newTrans.getId());

        try {
            PostRefundAdaptorVo vo = this.payAdaptor.createRefund(refundTrans);
            refundTrans.setTransNo(vo.getTransNo());
            refundTrans.setAmount(vo.getAmount());
            refundTrans.setId(newTrans.getId());
            refundTrans.setSuccessTime(Instant.now());
            this.refundTransRepository.update(refundTrans);
        }catch (Exception e){
            refundTrans.setStatus(RefundTrans.FAIL);
            this.refundTransRepository.update(refundTrans);
            throw e;
        }
        return refundTrans;
    }

    /**
     * modified ych
     * task 2023-dgn1-004
     * 取消支付
     * @param user
     */
    public void cancel(UserToken user){
        if (!this.allowStatus(CANCEL)){
            String statusName = this.getStatusName();
            if (statusName == null) {
                statusName = "";
            } else {
                statusName = "${" + statusName + "}";
            }
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(new Object[]{"支付交易", String.valueOf(id), statusName}));
        }
        this.payAdaptor.cancelOrder(this);
        PayTrans newTrans = new PayTrans();
        newTrans.setStatus(CANCEL);
        newTrans.setId(this.getId());
        this.payTransRepostory.update(newTrans);
    }

    /**
     * 调账
     * @param user
     */
    public void adjust(UserToken user){
        if (!this.allowStatus(SUCCESS)){
            String statusName = this.getStatusName();
            if (statusName == null) {
                statusName = "";
            } else {
                statusName = "${" + statusName + "}";
            }
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(new Object[]{"支付交易", String.valueOf(id), statusName}));
        }
        PayTrans newTrans = new PayTrans();
        newTrans.setStatus(SUCCESS);
        newTrans.setId(this.getId());
        this.payTransRepostory.update(newTrans);
    }

    /**
     * 支付单描述
     */
    @Setter
    @Getter
    private String description;

    /**
     * 支付用户id
     */
    @Setter
    @Getter
    private String spOpenid;

    /**
     * 交易结束时间
     */
    @Getter
    private Instant timeExpire;

    public void setTimeExpire(Instant timeExpire){
        this.timeExpire = timeExpire;
    }

    public void setTimeExpire(LocalDateTime timeExpire){
        this.timeExpire = timeExpire.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant();
    }
    /**
     * 交易开始时间
     */
    @Getter
    private Instant timeBegin;

    public void setTimeBegin(Instant timeBegin){
        this.timeBegin = timeBegin;
    }

    public void setTimeBegin(LocalDateTime timeBegin){
        this.timeBegin = timeBegin.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toInstant();
    }
    /**
     * 预支付id
     */
    @Setter
    @Getter
    private String prepayId;

    /**
     * 待分账金额
     */
    @Setter
    @Getter
    private Long divAmount;


    @ToString.Exclude
    @JsonIgnore
    @Setter
    private RefundTransRepository refundTransRepository;
    /**
     * 关联的退款交易
     */
    @ToString.Exclude
    @JsonIgnore
    private PageInfo<RefundTrans> refundTransList;

    public PageInfo<RefundTrans> getRefundTransList() throws BusinessException {
        if (Objects.isNull(this.refundTransList) && Objects.nonNull(this.refundTransRepository)){
            this.refundTransList = this.refundTransRepository.retrieveByPayTransId(this.id, 1, MAX_RETURN);
        }
        return this.refundTransList;
    }

    /**
     * 已经退回和正在处理中的退款总额
     * @author Ming Qiu
     * <p>
     * date: 2022-11-15 15:25
     * @return
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    public Long getRefundAmount(){
        PageInfo<RefundTrans> refundList = this.getRefundTransList();
        if (Objects.isNull(refundList) || Objects.isNull(refundList.getContent())) {
            return 0L;
        }
        return refundList.getContent().stream()
            .filter(trans -> RefundTrans.FAIL != trans.getStatus())
            .map(RefundTrans::getAmount)
            .reduce((x,y)->x + y)
            .orElse(0L);
    }
}
