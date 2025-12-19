package cn.edu.xmu.oomall.service.dao.bo;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import cn.edu.xmu.oomall.service.dao.ServiceOrderDao;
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
    public static final Byte STATUS_VALID = 0; // 有效
    @ToString.Exclude
    public static final Byte STATUS_PAUSED = 1; // 暂停
    @ToString.Exclude
    public static final Byte STATUS_FINISHED = 2; // 结束
    @ToString.Exclude
    public static final Map<Byte, String> STATUS_NAMES = new HashMap<>() {{
        put(STATUS_VALID, "有效");
        put(STATUS_PAUSED, "暂停");
        put(STATUS_FINISHED, "结束");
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
    private LocalDateTime service_time;// 服务时间
    @Setter
    @ToString.Exclude
    private ServiceOrderDao serviceOrderDao;



}
