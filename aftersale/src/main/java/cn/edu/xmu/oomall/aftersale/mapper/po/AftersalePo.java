package cn.edu.xmu.oomall.aftersale.mapper.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AftersalePo {
    private Long id;
    private String aftersaleSn;
    private Integer type;
    private Integer quantity;
    private String address;
    private String contact;
    private String mobile;
    private String serialNo;
    private Long OrderId;
    private int orderItemId;
    private Integer status;
    private Long applyRefundAmount;
    private LocalDateTime time;
    private Integer result;
    private String reasonCustomer;
    private String reasonShop;
    private Long shopId;
    private String serviceOrderId;
    private Long expressId;
    private LocalDateTime confirmTime;
    private Long confirmedBy;
    private Long creatorId;
    private String creatorName;
    private Long modifierId;
    private String modifierName;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
    private Byte beDeleted;
}