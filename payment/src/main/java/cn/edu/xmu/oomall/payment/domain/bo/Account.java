//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.payment.domain.ChannelRepository;
import cn.edu.xmu.oomall.payment.domain.PayTransRepostory;
import cn.edu.xmu.oomall.payment.domain.AccountRepository;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptor;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.domain.channel.vo.PostPayTransAdaptorVo;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.AccountPo;
import cn.edu.xmu.oomall.payment.model.PaymentReturnNo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.*;

import static cn.edu.xmu.oomall.payment.domain.bo.PayTrans.NEW;

/**
 * 商铺收款账号
 */
@ToString(callSuper = true, doNotUseGetters = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({AccountPo.class})
@CopyNotNullTo(AccountPo.class)
@Slf4j
public class Account implements Serializable {

    /**
     * 有效
     */
    @JsonIgnore
    public static Byte VALID = 0;
    /**
     * 无效
     */
    @JsonIgnore
    public static Byte INVALID = 1;

    /**
     *  删除
     */
    @JsonIgnore
    public static Byte ABANDONED = 2;

    /**
     * 允许的状态迁移
     */
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<>(){
        {
            put(VALID, new HashSet<>(){
                {
                    add(INVALID);
                }
            });
            put(INVALID, new HashSet<>(){
                {
                    add(VALID);
                    add(ABANDONED);
                }
            });
        }
    };

    /**
     * 状态和名称的对应
     */
    public static final Map<Byte, String> STATUSNAMES = new HashMap(){
        {
            put(VALID, "Obj.VALID");
            put(INVALID, "Obj.INVALID");
            put(ABANDONED, "Obj.ABANDONED");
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

        if (!Objects.isNull(status) && !Objects.isNull(this.status)){
            Set<Byte> allowStatusSet = toStatus.get(this.status);
            if (!Objects.isNull(allowStatusSet)) {
                ret = allowStatusSet.contains(status);
            }
        }
        return ret;
    }

    @Setter
    @Getter
    private Long id;

    @Setter
    @Getter
    private String creator;
    @Setter
    @Getter
    private String modifier;
    @Setter
    @Getter
    private Instant gmtCreate;
    @Setter
    @Getter
    private Instant gmtModified;
    /**
     * 商铺id
     */
    @Setter
    @Getter
    private Long shopId;

    /**
     * 子商户号
     */
    @Setter
    @Getter
    private String subMchid;

    /**
     * 状态
     */
    @Setter
    private Byte status;

    /**
     * 支付渠道
     */
    @ToString.Exclude
    @JsonIgnore
    private Channel channel;

    @Setter
    @Getter
    private Long channelId;

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private ChannelRepository channelRepository;

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private AccountRepository accountRepository;

    @ToString.Exclude
    @JsonIgnore
    private PayAdaptor payAdaptor;

    public void setPayAdaptor(PayAdaptorFactory factory){
        this.payAdaptor = factory.createPayAdaptor(this.getChannel());
    }

    public Channel getChannel(){
        if (Objects.isNull(this.channel) && Objects.nonNull(this.channelRepository)){
            log.debug("getChannel: this.channelId = {}", this.channelId);
            this.channel = this.channelRepository.findById(this.channelId);
        }
        return this.channel;
    }

    public void setChannel(Channel channel){
        this.channel = channel;
    }

    /**
     * 解约账户
     */
    public String cancel(){
        //如果该商铺支付渠道的状态是有效的，不允许删除
        String key =  this.changeStatus(ABANDONED);
        this.payAdaptor.cancelChannel(this);
        return key;
    }
    @JsonIgnore
    public Byte getStatus() {
        Channel channel = this.getChannel();
        if (channel != null && Channel.VALID.equals(channel.getStatus())) {
            return this.status;
        }else{
            //支付渠道无效
            return Account.INVALID;
        }
    }

    /**
     * 有效商户支付渠道
     */
    public String valid(){
        return this.changeStatus(VALID);
    }

    /**
     * 无效商户支付渠道
     */
    public String invalid(){
        return this.changeStatus(INVALID);
    }

    /**
     * 修改状态
     * @param status 状态
     * @return
     */
    private String changeStatus(Byte status){
        if (!this.allowStatus(status)){
            String[] args = new String[]{"${Account.name}", this.id.toString(), String.format("${%s}",Channel.STATUSNAMES.get(this.status))};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }
        Account newAccount = new Account();
        newAccount.setStatus(status);
        newAccount.setId(id);
        newAccount.setChannelId(this.channelId);
        return this.accountRepository.update(newAccount);
    }
    @ToString.Exclude
    @JsonIgnore
    @Setter
    private PayTransRepostory payTransRepostory;

    /**
     * 创建支付
     * @param payTrans 支付交易值对象
     * @return 支付渠道返回值
     * modified by ych
     * task-2023-dgn1-004
     */
    public PostPayTransAdaptorVo createPayment(PayTrans payTrans){
        if (this.status.equals(INVALID)) {
            String[] args = new String[]{this.getChannel().getName()};
            throw new BusinessException(PaymentReturnNo.CHANNEL_INVALID, JacksonUtil.toJson(args));
        }
        payTrans.setShopId(this.shopId);
        payTrans.setStatus(NEW);
        payTrans.setAccountRepository(this.accountRepository);
        payTrans.account = this;  // 直接设置 account 字段，避免在 createPayment 中再次查询
        PayTrans newObj = this.payTransRepostory.insert(payTrans);
        // 确保插入后返回的对象也有 accountRepository 和 account
        newObj.setAccountRepository(this.accountRepository);
        newObj.account = this;
        log.debug("createPayment: payAdaptor = {}, newObj = {}", payAdaptor, newObj);

        PostPayTransAdaptorVo adaptorVo = this.payAdaptor.createPayment(newObj);
        PayTrans updateTrans = new PayTrans();
        updateTrans.setId(newObj.getId());
        if (Objects.nonNull(adaptorVo.getPrepayId())) {
            updateTrans.setPrepayId(adaptorVo.getPrepayId());
        }
        adaptorVo.setId(newObj.getId());
        this.payTransRepostory.update(updateTrans);

        log.debug("createPayment: dto = {}", adaptorVo);
        return adaptorVo;
    }
}
