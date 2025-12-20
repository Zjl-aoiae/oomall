//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.dao.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 售后单业务对象
 */
@ToString(callSuper = true, doNotUseGetters = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({AftersalePo.class})
@CopyTo({AftersalePo.class})
@Slf4j
public class Aftersale implements Serializable {

    /**
     * 售后类型：换货
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_EXCHANGE = 0;

    /**
     * 售后类型：退货
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_RETURN = 1;

    /**
     * 售后类型：维修
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_REPAIR = 2;

    /**
     * 售后类型：退款
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_REFUND = 3;

    /**
     * 售后状态：申请
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_NEW = 0;

    /**
     * 售后状态：处理中
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_PROCESSING = 1;

    /**
     * 售后状态：待买家寄回
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_WAIT_SEND_BACK = 2;

    /**
     * 售后状态：待商户验收
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_WAIT_RECEIVE = 3;

    /**
     * 售后状态：待商户寄出
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_WAIT_SEND_OUT = 4;

    /**
     * 售后状态：已完成
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_FINISHED = 5;

    /**
     * 售后状态：已取消
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_CANCELLED = 6;

    /**
     * 售后状态：已拒绝
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_REJECTED = 7;

    /**
     * 类型和名称的对应
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> TYPENAMES = new HashMap<Byte, String>() {
        {
            put(TYPE_EXCHANGE, "换货");
            put(TYPE_RETURN, "退货");
            put(TYPE_REPAIR, "维修");
            put(TYPE_REFUND, "退款");
        }
    };

    /**
     * 状态和名称的对应
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> STATUSNAMES = new HashMap<Byte, String>() {
        {
            put(STATUS_NEW, "申请");
            put(STATUS_PROCESSING, "处理中");
            put(STATUS_WAIT_SEND_BACK, "待买家寄回");
            put(STATUS_WAIT_RECEIVE, "待商户验收");
            put(STATUS_WAIT_SEND_OUT, "待商户寄出");
            put(STATUS_FINISHED, "已完成");
            put(STATUS_CANCELLED, "已取消");
            put(STATUS_REJECTED, "已拒绝");
        }
    };

    /**
     * 允许的状态迁移
     */
    @JsonIgnore
    @ToString.Exclude
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<Byte, Set<Byte>>() {
        {
            put(STATUS_NEW, new HashSet<Byte>() {
                {
                    add(STATUS_PROCESSING);
                    add(STATUS_CANCELLED);
                    add(STATUS_REJECTED);
                    add(STATUS_FINISHED); // 退款类型可以直接完成
                    add(STATUS_WAIT_SEND_BACK); // 退货/换货类型确认后直接进入待寄回状态
                }
            });
            put(STATUS_PROCESSING, new HashSet<Byte>() {
                {
                    add(STATUS_WAIT_SEND_BACK);
                    add(STATUS_WAIT_RECEIVE);
                    add(STATUS_WAIT_SEND_OUT);
                    add(STATUS_CANCELLED);
                    add(STATUS_REJECTED);
                }
            });
            put(STATUS_WAIT_SEND_BACK, new HashSet<Byte>() {
                {
                    add(STATUS_WAIT_RECEIVE);
                }
            });
            put(STATUS_WAIT_RECEIVE, new HashSet<Byte>() {
                {
                    add(STATUS_WAIT_SEND_OUT);
                    add(STATUS_FINISHED);
                    add(STATUS_REJECTED); // 商户验收时可以拒绝
                }
            });
            put(STATUS_WAIT_SEND_OUT, new HashSet<Byte>() {
                {
                    add(STATUS_FINISHED);
                }
            });
        }
    };

    /**
     * 是否允许状态迁移
     */
    public boolean allowStatus(Byte status) {
        boolean ret = false;
        if (!Objects.isNull(status) && !Objects.isNull(this.status)) {
            Set<Byte> allowStatusSet = toStatus.get(this.status);
            if (!Objects.isNull(allowStatusSet)) {
                ret = allowStatusSet.contains(status);
            }
        }
        return ret;
    }

    /**
     * 获得当前状态名称
     */
    @JsonIgnore
    public String getStatusName() {
        return STATUSNAMES.get(this.status);
    }

    /**
     * 获得当前类型名称
     */
    @JsonIgnore
    public String getTypeName() {
        return TYPENAMES.get(this.type);
    }

    /**
     * 是否为退换货类型
     */
    @JsonIgnore
    public boolean isReturnOrExchange() {
        return Objects.equals(this.type, TYPE_RETURN) || Objects.equals(this.type, TYPE_EXCHANGE);
    }

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private Long orderItemId;

    @Getter
    @Setter
    private Long customerId;

    @Getter
    @Setter
    private Long shopId;

    @Getter
    @Setter
    private String aftersaleSn;

    @Getter
    @Setter
    private Byte type;

    @Getter
    @Setter
    private String reason;

    @Getter
    @Setter
    private String conclusion;

    @Getter
    @Setter
    private Long quantity;

    @Getter
    @Setter
    private Long regionId;

    @Getter
    @Setter
    private String address;

    @Getter
    @Setter
    private String consignee;

    @Getter
    @Setter
    private String mobile;

    @Getter
    @Setter
    private Byte status;

    @Getter
    @Setter
    private Long serviceId;

    @Getter
    @Setter
    private String serialNo;

    @Getter
    @Setter
    private String name;

    @Getter
    @Setter
    private Long creatorId;

    @Getter
    @Setter
    private String creatorName;

    @Getter
    @Setter
    private Long modifierId;

    @Getter
    @Setter
    private String modifierName;

    @Getter
    @Setter
    private LocalDateTime gmtCreate;

    @Getter
    @Setter
    private LocalDateTime gmtModified;

    @Getter
    @Setter
    private Byte inArbitrated;

    @Setter
    @ToString.Exclude
    @JsonIgnore
    private AftersaleDao aftersaleDao;

    /**
     * 修改状态
     */
    public void changeStatus(Byte newStatus, UserToken user) {
        if (!allowStatus(newStatus)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format(ReturnNo.STATENOTALLOW.getMessage(), "售后单", this.id, getStatusName()));
        }
        this.status = newStatus;
        this.modifierId = user.getId();
        this.modifierName = user.getName();
        this.gmtModified = LocalDateTime.now();
    }

    /**
     * 取消售后单
     */
    public void cancel(UserToken user) {
        if (!Objects.equals(this.status, STATUS_NEW) && !Objects.equals(this.status, STATUS_PROCESSING)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("售后单(id=%d)只能在申请或处理中状态取消", this.id));
        }
        changeStatus(STATUS_CANCELLED, user);
    }

    /**
     * 审核售后单
     */
    public void confirm(Boolean confirm, String conclusion, Byte type, UserToken user) {
        if (!Objects.equals(this.status, STATUS_NEW)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("售后单(id=%d)只能在申请状态审核", this.id));
        }
        if (confirm) {
            if (Objects.nonNull(type)) {
                this.type = type;
            }
            if (isReturnOrExchange()) {
                changeStatus(STATUS_WAIT_SEND_BACK, user);
            } else if (Objects.equals(this.type, TYPE_REPAIR)) {
                changeStatus(STATUS_PROCESSING, user);
            } else {
                changeStatus(STATUS_FINISHED, user);
            }
        } else {
            changeStatus(STATUS_REJECTED, user);
        }
        if (Objects.nonNull(conclusion)) {
            this.conclusion = conclusion;
        }
    }

    /**
     * 商户验收
     */
    public void receive(Boolean confirm, String conclusion, String serialNo, UserToken user) {
        if (!isReturnOrExchange()) {
            throw new BusinessException(ReturnNo.AFTERSALE_NOT_RETURNCHANGE,
                    String.format(ReturnNo.AFTERSALE_NOT_RETURNCHANGE.getMessage(), this.id));
        }
        if (!Objects.equals(this.status, STATUS_WAIT_RECEIVE)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("售后单(id=%d)只能在待商户验收状态验收", this.id));
        }
        if (confirm) {
            if (Objects.equals(this.type, TYPE_EXCHANGE)) {
                changeStatus(STATUS_WAIT_SEND_OUT, user);
            } else {
                changeStatus(STATUS_FINISHED, user);
            }
        } else {
            changeStatus(STATUS_REJECTED, user);
        }
        if (Objects.nonNull(conclusion)) {
            this.conclusion = conclusion;
        }
        if (Objects.nonNull(serialNo)) {
            this.serialNo = serialNo;
        }
    }
}

