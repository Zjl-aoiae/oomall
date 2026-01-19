//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.payment.domain.ChannelRepository;
import cn.edu.xmu.oomall.payment.domain.AccountRepository;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptor;
import cn.edu.xmu.oomall.payment.domain.channel.PayAdaptorFactory;
import cn.edu.xmu.oomall.payment.infrastructure.mapper.po.ChannelPo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 商户支付渠道
 */
@ToString(doNotUseGetters = true)
@EqualsAndHashCode
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({ChannelPo.class})
@CopyNotNullTo(ChannelPo.class)
public class Channel implements Serializable {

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
     * 状态和名称的对应
     */
    public static final Map<Byte, String> STATUSNAMES = new HashMap(){
        {
            put(VALID, "Obj.VALID");
            put(INVALID, "Obj.INVALID");
        }
    };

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
            Set<Byte> allowStatusSet = toStatus.get(this.status);
            if (null != allowStatusSet) {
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
     * 平台应用id
     */
    @Setter
    @Getter
    private String spAppid;

    /**
     * 渠道名称
     */
    @Setter
    @Getter
    private String name;

    /**
     * 平台商户号
     */
    @Setter
    @Getter
    private String spMchid;

    /**
     * 开始时间
     */
    @Setter
    @Getter
    private Instant beginTime;

    /**
     * 结束时间
     */
    @Setter
    @Getter
    private Instant endTime;

    /**
     *  状态
     */
    @Setter
    @Getter
    private Byte status;

    /**
     * 适配对象名
     */
    @Setter
    @Getter
    private String beanName;

    /**
     * 通知地址
     */
    @Setter
    @Getter
    private String notifyUrl;

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private AccountRepository accountRepository;

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private ChannelRepository channelRepository;

    @ToString.Exclude
    @JsonIgnore
    private PayAdaptor payAdaptor;

    public void setPayAdaptor(PayAdaptorFactory factory){
        this.payAdaptor = factory.createPayAdaptor(this);
    }

    /**
     * 创建一个商铺支付渠道
     * @param account 商铺收款账号
     * @return
     */
    public Account createAccount(Account account){
        account.setStatus(Account.INVALID);
        account.setChannelId(this.getId());
        account.setChannel(this); // Set channel before calling createChannel
        Account newOne = this.accountRepository.insert(account);
        this.payAdaptor.createChannel(account);
        return newOne;
    }

    /**
     * 使支付渠道有效
     * @param user 操作者
     * @return 删除的Redis Key
     */
    public String valid(UserToken user){
        return this.changeStatus(Channel.VALID, user);
    }

    /**
     * 使支付渠道无效
     * @param user 操作者
     * @return 删除的Redis Key
     */
    public String invalid(UserToken user){
        return this.changeStatus(Channel.INVALID, user);
    }

    /**
     * 修改支付渠道的状态
     * @param status 修改的状态
     * @param user 登录用户
     */
    private String changeStatus(Byte status, UserToken user){
        if (!this.allowStatus(status)){
            String[] args = new String[]{"${Channel.name}", this.id.toString(), String.format("${%s}",Channel.STATUSNAMES.get(this.status))};
            throw new BusinessException(ReturnNo.STATENOTALLOW, JacksonUtil.toJson(args));
        }

        if(Objects.isNull(this.channelRepository)){
            throw new IllegalArgumentException("Channel.changeStatus: channelDao is null");
        }
        Channel newChannel = new Channel();
        newChannel.setId(this.id);
        newChannel.setStatus(status);
        return this.channelRepository.save(newChannel);
    }
}
