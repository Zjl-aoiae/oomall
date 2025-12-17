package cn.edu.xmu.oomall.service.mapper.po;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

public class ServiceOrderPo {
    @Getter
    @Setter
    private long id;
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
    private String serialNo;          // 服务对象的商品串号
    @Setter
    @Getter
    private String maintainerName;    // 服务人员姓名
    @Setter
    @Getter
    private String maintainerPhone;   // 服务人员电话
    @Setter
    @Getter
    private Byte serviceComefrom;     // 服务来源
    private LocalDateTime service_time;// 服务时间



}
