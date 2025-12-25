package cn.edu.xmu.oomall.service.dao.bo;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
import cn.edu.xmu.oomall.service.service.status.NoProviderState;
import cn.edu.xmu.oomall.service.service.status.UnstartedVisitState;
import cn.edu.xmu.oomall.service.service.status.UnstartedMailState;
import cn.edu.xmu.oomall.service.service.status.InProgressVisitState;
import cn.edu.xmu.oomall.service.service.status.InProgressMailState;
import cn.edu.xmu.oomall.service.service.status.PausedVisitState;
import cn.edu.xmu.oomall.service.service.status.PausedMailState;
import cn.edu.xmu.oomall.service.service.status.ServiceOrderStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

public class ServiceOrder{
    private static final long serialVersionUID = 1L;

    // 服务类型常量
    @ToString.Exclude
    public static final Byte TYPE_VISIT = 0; // 上门
    @ToString.Exclude
    public static final Byte TYPE_MAIL = 1; // 寄件
    @ToString.Exclude
    public static final Byte TYPE_OFFLINE = 2; // 线下
    @ToString.Exclude
    public static final Map<Byte, String> TYPE_NAMES = new HashMap<>() {{
        put(TYPE_VISIT, "上门");
        put(TYPE_MAIL, "寄件");
        put(TYPE_OFFLINE, "线下");
    }};
    public String getTypeName() {
        return TYPE_NAMES.get(this.type);
    }
    // 服务单状态常量
    @ToString.Exclude
    public static final Byte STATUS_NO_PROVIDER = 0;        // 尚未有服务商接单
    @ToString.Exclude
    public static final Byte STATUS_PROVIDER_ACCEPTED = 1; // 已有服务商接单但还没开始服务
    @ToString.Exclude
    public static final Byte STATUS_IN_PROGRESS = 2;       // 已有服务商接单并已经开始服务
    @ToString.Exclude
    public static final Byte STATUS_PAUSED = 3;            // 暂停
    @ToString.Exclude
    public static final Byte STATUS_FINISHED = 4;          // 已完成
    @ToString.Exclude
    public static final Byte STATUS_CANCELED = 5;           // 已取消
    @ToString.Exclude
    public static final Map<Byte, String> STATUS_NAMES = new HashMap<>() {{
        put(STATUS_NO_PROVIDER, "尚未有服务商接单");
        put(STATUS_PROVIDER_ACCEPTED, "已有服务商接单但还没开始服务");
        put(STATUS_IN_PROGRESS, "已有服务商接单并已经开始服务");
        put(STATUS_PAUSED, "暂停");
        put(STATUS_FINISHED, "已完成");
        put(STATUS_CANCELED, "已取消");
    }};
    public String getStatusName() {
        return STATUS_NAMES.get(this.status);
    }
    // 服务来源常量
    @ToString.Exclude
    public static final Byte COMEFROM_PRE_SALE = 0; // 售前
    @ToString.Exclude
    public static final Byte COMEFROM_AFTER_SALE = 1; // 售后
    @ToString.Exclude
    public static final Map<Byte, String> COMEFROM_NAMES = new HashMap<>() {{
        put(COMEFROM_PRE_SALE, "售前");
        put(COMEFROM_AFTER_SALE, "售后");
    }};
    // 状态迁移规则
    @ToString.Exclude
    private static final Map<Byte, Set<Byte>> toStatus = new HashMap<>() {{
        // 尚未有服务商接单 → 可以转为：已接单、已取消
        put(STATUS_NO_PROVIDER, new HashSet<>() {{
            add(STATUS_PROVIDER_ACCEPTED);  // 服务商接单
            add(STATUS_CANCELED);            // 取消
        }});
        
        // 已有服务商接单但还没开始服务 → 可以转为：进行中、暂停、已取消
        put(STATUS_PROVIDER_ACCEPTED, new HashSet<>() {{
            add(STATUS_IN_PROGRESS);        // 开始服务
            add(STATUS_PAUSED);             // 暂停
            add(STATUS_CANCELED);           // 取消
        }});
        
        // 已有服务商接单并已经开始服务 → 可以转为：暂停、已完成、已取消
        put(STATUS_IN_PROGRESS, new HashSet<>() {{
            add(STATUS_PAUSED);              // 暂停
            add(STATUS_FINISHED);           // 完成
            add(STATUS_CANCELED);            // 取消
        }});
        
        // 暂停 → 可以转为：进行中、已完成、已取消
        put(STATUS_PAUSED, new HashSet<>() {{
            add(STATUS_IN_PROGRESS);         // 恢复服务
            add(STATUS_FINISHED);            // 完成
            add(STATUS_CANCELED);            // 取消
        }});
        
        // 已完成和已取消是终态，不允许再迁移
    }};

    @Getter
    @Setter
    private Long id;                   // 主键 ID
    private Long aftersaleId;
    @Getter
    @Setter
    private Byte type;                 // 服务类型
    private String address;            // 服务地址
    private String consignee;          // 联系人
    private String mobile;             // 联系电话
    @Getter
    @Setter
    private String serviceSN;          // 服务单号
    @Getter
    @Setter
    private Byte status;               // 服务单状态
    private String description;        // 描述
    @Getter
    @Setter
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
    @Getter
    @Setter
    private Long serviceId;            // 服务 ID（售后单 ID）
    @Getter
    @Setter
    private Long shopId;               // 店铺 ID
    @Getter
    @Setter
    private Long serviceProviderId;    // 服务商ID
    @Getter
    @Setter
    private LocalDateTime service_time;// 服务时间
    @Setter
    @ToString.Exclude
    private ServiceOrderDao serviceOrderDao;

    /**
     * 取消服务单（对应时序图第7步：cancel）
     * @param reason 取消原因（来自API的result参数）
     */
    public void cancel(String reason) {
        // 根据状态和类型选择实现类
        ServiceOrderStatus statusHandler = getStatusHandler();
        // 调用status接口的cancelServiceOrder方法（时序图第8步）
        statusHandler.cancelServiceOrder(this, reason);
    }

    /**
     * 根据状态和类型获取对应的状态处理类
     * @return 状态处理类
     */
    private ServiceOrderStatus getStatusHandler() {
        if (this.status == null) {
            throw new BusinessException(ReturnNo.SERVICE_WRONG_STATUS);
        }
        
        if (this.status.equals(STATUS_NO_PROVIDER)) {
            return new NoProviderState();
        } else if (this.status.equals(STATUS_PROVIDER_ACCEPTED)) {
            if (this.type != null && this.type.equals(TYPE_MAIL)) {
                return new UnstartedMailState();
            } else {
                return new UnstartedVisitState();
            }
        } else if (this.status.equals(STATUS_IN_PROGRESS)) {
            if (this.type != null && this.type.equals(TYPE_MAIL)) {
                return new InProgressMailState();
            } else {
                return new InProgressVisitState();
            }
        } else if (this.status.equals(STATUS_PAUSED)) {
            if (this.type != null && this.type.equals(TYPE_MAIL)) {
                return new PausedMailState();
            } else {
                return new PausedVisitState();
            }
        } else {
            throw new BusinessException(ReturnNo.SERVICE_WRONG_STATUS);
        }
    }

}
