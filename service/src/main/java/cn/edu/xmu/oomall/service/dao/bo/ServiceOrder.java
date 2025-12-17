package cn.edu.xmu.oomall.service.dao.bo;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.OOMallObject;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

public class ServiceOrder extends OOMallObject implements Serializable {
    private static final long serialVersionUID = 1L;

    // 服务类型常量
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_VISIT = 0; // 上门
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_MAIL = 1; // 寄件
    @JsonIgnore
    @ToString.Exclude
    public static final Byte TYPE_OFFLINE = 2; // 线下
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> TYPE_NAMES = new HashMap<>() {{
        put(TYPE_VISIT, "上门");
        put(TYPE_MAIL, "寄件");
        put(TYPE_OFFLINE, "线下");
    }};
    @JsonIgnore
    public String getTypeName() {
        return TYPE_NAMES.get(this.type);
    }
    // 服务单状态常量
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_VALID = 0; // 有效
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_PAUSED = 1; // 暂停
    @JsonIgnore
    @ToString.Exclude
    public static final Byte STATUS_FINISHED = 2; // 结束
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> STATUS_NAMES = new HashMap<>() {{
        put(STATUS_VALID, "有效");
        put(STATUS_PAUSED, "暂停");
        put(STATUS_FINISHED, "结束");
    }};
    @JsonIgnore
    public String getStatusName() {
        return STATUS_NAMES.get(this.status);
    }
    // 服务来源常量
    @JsonIgnore
    @ToString.Exclude
    public static final Byte COMEFROM_PRE_SALE = 0; // 售前
    @JsonIgnore
    @ToString.Exclude
    public static final Byte COMEFROM_AFTER_SALE = 1; // 售后
    @JsonIgnore
    @ToString.Exclude
    public static final Map<Byte, String> COMEFROM_NAMES = new HashMap<>() {{
        put(COMEFROM_PRE_SALE, "售前");
        put(COMEFROM_AFTER_SALE, "售后");
    }};
    @JsonIgnore
    public String getComefromName() {
        return COMEFROM_NAMES.get(this.service_comefrom);
    }
    // 状态迁移规则
    @JsonIgnore
    @ToString.Exclude
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<>() {{
        put(STATUS_VALID, new HashSet<>() {{
            add(STATUS_PAUSED);   // 有效→暂停
            add(STATUS_FINISHED); // 有效→结束
        }});
        put(STATUS_PAUSED, new HashSet<>() {{
            add(STATUS_VALID);    // 暂停→有效
            add(STATUS_FINISHED); // 暂停→结束
        }});
        // 结束状态无允许的迁移
    }};
    
    private Byte type;                 // 服务类型
    private String address;            // 服务地址
    private String consignee;          // 联系人
    private String mobile;             // 联系电话
    private String serviceSN;          // 服务单号
    @Getter
    @Setter
    private Byte status;               // 服务单状态
    private String description;        // 描述
    private String result;             // 服务结果
    @Setter
    @Getter
    private String serial_no;          // 服务对象的商品串号
    @Setter
    @Getter
    private String maintainer_name;    // 服务人员姓名
    @Setter
    @Getter
    private String maintainer_phone;   // 服务人员电话
    @Setter
    @Getter
    private Byte service_comefrom;     // 服务来源
    private LocalDateTime service_time;// 服务时间
    @Setter
    @JsonIgnore
    @ToString.Exclude
    private ServiceOrderDao serviceOrderDao;
    public boolean allowStatus(Byte status) {
        if (null == status || null == this.status) {
            return false;
        }
        Set<Byte> allowStatusSet = toStatus.get(this.status);
        return allowStatusSet != null && allowStatusSet.contains(status);
    }
    public void finish(UserToken user) {
        Byte targetStatus = STATUS_FINISHED;
        if (!this.allowStatus(targetStatus)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format(ReturnNo.STATENOTALLOW.getMessage(), "服务单", this.getId(), this.getStatusName()));
        }
        this.changeStatus(targetStatus, user);
    }
    public void cancel(UserToken user) {
        Byte targetStatus = STATUS_PAUSED;
        if (!this.allowStatus(targetStatus)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format(ReturnNo.STATENOTALLOW.getMessage(), "服务单", this.getId(), this.getStatusName()));
        }
        this.changeStatus(targetStatus, user);
    }

    private void changeStatus(Byte status, UserToken user) {
        if (!this.allowStatus(status)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format(ReturnNo.STATENOTALLOW.getMessage(), "服务单", this.id, this.getStatusName()));
        }
        // 构造仅包含ID和新状态的对象用于持久化
        ServiceOrder order = new ServiceOrder();
        order.setId(this.id);
        order.setStatus(status);
        this.serviceOrderDao.save(order, user);
        // 更新当前对象状态，避免内存与数据库不一致
        this.status = status;
    }

    @Override
    public void setGmtCreate(LocalDateTime gmtCreate) {

    }

    @Override
    public void setGmtModified(LocalDateTime gmtModified) {

    }
}
