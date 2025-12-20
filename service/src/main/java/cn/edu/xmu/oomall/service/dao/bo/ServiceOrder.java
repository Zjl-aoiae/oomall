//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.dao.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.mapper.po.ServiceOrderPo;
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
 * 服务单业务对象
 */
@ToString(callSuper = true, doNotUseGetters = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({ServiceOrderPo.class})
@CopyTo({ServiceOrderPo.class})
@Slf4j
public class ServiceOrder implements Serializable {

    /**
     * 服务类型：上门
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_ON_SITE = 0;

    /**
     * 服务类型：寄件
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_SHIPPING = 1;

    /**
     * 服务类型：线下
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_OFFLINE = 2;

    /**
     * 服务单状态：待接受
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_PENDING = 0;

    /**
     * 服务单状态：已接受
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_ACCEPTED = 1;

    /**
     * 服务单状态：处理中
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_PROCESSING = 2;

    /**
     * 服务单状态：已完成
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_FINISHED = 3;

    /**
     * 服务单状态：已取消
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_CANCELLED = 4;

    /**
     * 服务单状态：已拒绝
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_REFUSED = 5;

    /**
     * 类型和名称的对应
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> TYPENAMES = new HashMap<Byte, String>() {
        {
            put(TYPE_ON_SITE, "上门");
            put(TYPE_SHIPPING, "寄件");
            put(TYPE_OFFLINE, "线下");
        }
    };

    /**
     * 状态和名称的对应
     */
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> STATUSNAMES = new HashMap<Byte, String>() {
        {
            put(STATUS_PENDING, "待接受");
            put(STATUS_ACCEPTED, "已接受");
            put(STATUS_PROCESSING, "处理中");
            put(STATUS_FINISHED, "已完成");
            put(STATUS_CANCELLED, "已取消");
            put(STATUS_REFUSED, "已拒绝");
        }
    };

    /**
     * 允许的状态迁移
     */
    @JsonIgnore
    @ToString.Exclude
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<Byte, Set<Byte>>() {
        {
            put(STATUS_PENDING, new HashSet<Byte>() {
                {
                    add(STATUS_ACCEPTED);
                    add(STATUS_REFUSED);
                    add(STATUS_CANCELLED);
                }
            });
            put(STATUS_ACCEPTED, new HashSet<Byte>() {
                {
                    add(STATUS_PROCESSING);
                    add(STATUS_CANCELLED);
                }
            });
            put(STATUS_PROCESSING, new HashSet<Byte>() {
                {
                    add(STATUS_FINISHED);
                    add(STATUS_CANCELLED);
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
     * 是否为寄件类型
     */
    @JsonIgnore
    public boolean isShippingType() {
        return Objects.equals(this.type, TYPE_SHIPPING);
    }

    @JsonIgnore
    @ToString.Exclude
    private ServiceOrderDao serviceOrderDao;

    public void setServiceOrderDao(ServiceOrderDao serviceOrderDao) {
        this.serviceOrderDao = serviceOrderDao;
    }

    /**
     * 保存服务单
     */
    public void save(cn.edu.xmu.javaee.core.model.UserToken userToken) {
        if (Objects.isNull(this.serviceOrderDao)) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, "ServiceOrderDao未设置");
        }
        this.serviceOrderDao.save(this, userToken);
    }

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private Long maintainerId;

    @Getter
    @Setter
    private Long shopId;

    @Getter
    @Setter
    private Long productId;

    @Getter
    @Setter
    private String serialNo;

    @Getter
    @Setter
    private Byte type;

    @Getter
    @Setter
    private String description;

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
    private String result;

    @Getter
    @Setter
    private String maintainerName;

    @Getter
    @Setter
    private String maintainerMobile;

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
}

