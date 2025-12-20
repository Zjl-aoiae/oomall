package cn.edu.xmu.oomall.aftersale.mapper.po; // 建议移到 model 包

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;

@Entity
@Table(name = "aftersale_order")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Aftersale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aftersale_sn", length = 50, unique = true, nullable = false)
    private String aftersaleSn;

    @Column(name = "type")
    private Integer type;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "contact", length = 50)
    private String contact;

    @Column(name = "mobile", length = 20)
    private String mobile;

    @Column(name = "serial_no", length = 100)
    private String serialNo;

    @Column(name = "order_id")
    private Long orderId; // 注意：数据库字段是 order_id，原PO中是 OrderId

    @Column(name = "order_item_id")
    private Integer orderItemId;

    @Column(name = "status")
    private Integer status; // 0待审核 1待退款 2待退货 3待服务 4已拒绝 5已完成 6已取消

    @Column(name = "apply_refund_amount")
    private Long applyRefundAmount;

    @Column(name = "time")
    private LocalDateTime time;

    @Column(name = "result")
    private Integer result;

    @Column(name = "reason_customer", length = 500)
    private String reasonCustomer;

    @Column(name = "reason_shop", length = 500)
    private String reasonShop;

    @Column(name = "shop_id")
    private Long shopId;

    @Column(name = "service_order_id", length = 100)
    private String serviceOrderId;

    @Column(name = "express_id")
    private Long expressId;

    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;
}