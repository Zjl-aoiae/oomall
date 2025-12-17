package cn.edu.xmu.oomall.aftersale.dao.bo;

import lombok.*;

import java.time.LocalDateTime;

@Setter
@Getter
@ToString(callSuper = true)
@NoArgsConstructor
public class AftersaleOrder {

    @Builder
    public AftersaleOrder(Long id, Long creatorId, String creatorName, Long modifierId, String modifierName,
                         LocalDateTime gmtCreate, LocalDateTime gmtModified,
                         String aftersaleSn, Integer type, Integer quantity, String address,
                         String contact, String mobile, String serialNo, Long orderId, int orderItemId,
                         Integer status, Long applyRefundAmount, LocalDateTime time,
                         Integer result, String reasonCustomer, String reasonShop,
                         Long shopId, String serviceOrderId, Long expressId,
                         LocalDateTime confirmTime) {
        super();
        this.type = type;
        this.quantity = quantity;
        this.address = address;
        this.contact = contact;
        this.mobile = mobile;
        this.serialNo = serialNo;
        this.orderItemId = orderItemId;
        this.status = status;
        this.applyRefundAmount = applyRefundAmount;
        this.time = time;
        this.result = result;
        this.reasonCustomer = reasonCustomer;
        this.reasonShop = reasonShop;
        this.shopId = shopId;
        this.serviceOrderId = serviceOrderId;
        this.expressId = expressId;
        this.confirmTime = confirmTime;
    }

    private Long id;

    private Integer type;                 // 0仅退款 1退货退款 2服务

    private Integer quantity;             // 售后数量

    private String address;               // 地址

    private String contact;               // 联系人

    private String mobile;                // 联系电话

    private String serialNo;              // 串号

    private Long orderId;                 // 订单ID

    private int orderItemId;             // 订单明细ID

    private Integer status;               // 状态：0未审核 1已审核 2待寄回验收 3服务商接受 5已完成

    private Long applyRefundAmount;       // 申请退款金额

    private LocalDateTime time;           // 申请时间

    private Integer result;               // 0审核通过 1审核不通过

    private String reasonCustomer;        // 顾客售后原因

    private String reasonShop;            // 商家审核结论

    private Long shopId;                  // 店铺ID

    private String serviceOrderId;        // 关联的服务单ID

    private Long expressId;               // 快递信息ID

    private LocalDateTime confirmTime;    // 审核时间

    private Long confirmedBy;             // 审核人

}