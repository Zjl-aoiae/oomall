//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain.bo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.payment.domain.PayTransRepostory;
import cn.edu.xmu.oomall.payment.domain.RefundTransRepository;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptor;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.RefundTransPo;
import cn.edu.xmu.oomall.payment.model.PaymentReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 退款交易
 */
@ToString(callSuper = true, doNotUseGetters = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@CopyFrom({RefundTransPo.class})
@CopyNotNullTo({RefundTransPo.class})
@Slf4j
public class RefundTrans extends Transaction{

    /**
     * 待退款
     */
    @JsonIgnore
    public static final Byte NEW = 0;
    /**
     * 已退款
     */
    @JsonIgnore
    public static final Byte SUCCESS = 1;
    /**
     * 错账
     */
    @JsonIgnore
    public static final Byte WRONG = 3;
    /**
     * 退款失败
     */
    @JsonIgnore
    public static final Byte FAIL = 4;

    public static final Map<Byte, String> STATUSNAMES = new HashMap(){
        {
            put(NEW, "RefundTrans.NEW");
            put(SUCCESS, "RefundTrans.SUCCESS");
            put(FAIL, "RefundTrans.FAIL");
            put(WRONG, "RefundTrans.WRONG");
        }
    };

    protected Map<Byte, Set<Byte>> getTransition(){
        return toStatus;
    };

    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<>(){
        {
            put(NEW, new HashSet<>(){
                {
                    add(FAIL);
                    add(WRONG);
                    add(SUCCESS);
                }
            });
            put(WRONG, new HashSet<>(){
                {
                    add(SUCCESS);
                }
            });
        }
    };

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

        if (null != status && null != this.status){
            Set<Byte> allowStatusSet = getTransition().get(this.status);
            if (null != allowStatusSet) {
                ret = allowStatusSet.contains(status);
            }
        }
        return ret;
    }

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private RefundTransRepository refundTransRepository;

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
     * 用户退回账号
     */
    @Setter
    @Getter
    private String userReceivedAccount;

    /**
     * 关联的支付交易
     */
    @ToString.Exclude
    @JsonIgnore
    private PayTrans payTrans;

    @Setter
    @Getter
    private Long payTransId;

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private PayTransRepostory payTransRepostory;


    public PayTrans getPayTrans(){
        if (null == this.payTrans && null != this.payTransRepostory){
            this.payTrans = this.payTransRepostory.findById(this.shopId, this.payTransId);
        }
        return this.payTrans;
    }


    @ToString.Exclude
    @JsonIgnore
    private PayAdaptor payAdaptor;

    public void setPayAdaptor(PayAdaptorFactory factory){
        payAdaptor = factory.createPayAdaptor(this.getChannel());
    }

    /**
     * 退款交易构造函数
     * @param payTrans 支付交易
     * @param amount 退款金额
     * @throws BusinessException
     * modified By Rui Li
     * task 2023-dgn1-005
     */
    public RefundTrans(PayTrans payTrans, Long amount) throws BusinessException{
        super();
        if (!PayTrans.SUCCESS.equals(payTrans.getStatus())){
            String statusName = payTrans.getStatusName();
            if (statusName == null) {
                statusName = "";
            } else {
                statusName = "${" + statusName + "}";
            }
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(new Object[]{"支付交易", String.valueOf(payTrans.getId()), statusName}));
        }

        // 判断退款金额总和小于支付金额
        if (amount + payTrans.getRefundAmount() > payTrans.getAmount()){
            throw new BusinessException(PaymentReturnNo.REFUND_MORE, JacksonUtil.toJson(new Object[]{String.valueOf(payTrans.getId())}));
        }

        this.amount = amount;
        this.accountId = payTrans.getAccountId();
        this.payTransId = payTrans.getId();
        this.outNo = payTrans.getOutNo();
        this.status = RefundTrans.NEW;
        this.shopId = payTrans.getShopId();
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
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(new Object[]{"退款交易", String.valueOf(id), statusName}));
        }
        RefundTrans newTrans = new RefundTrans();
        newTrans.setStatus(SUCCESS);
        newTrans.setId(this.getId());
        this.refundTransRepository.update(newTrans);
    }

}
