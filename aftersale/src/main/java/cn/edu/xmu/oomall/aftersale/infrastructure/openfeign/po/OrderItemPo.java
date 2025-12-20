//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单明细PO（用于接收订单模块返回的数据）
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class OrderItemPo {
    private Long id;
    private Long orderId;
    private Long onsaleId;
    private Integer quantity;
    private Long price;
    private Long discountPrice;
    private Long point;
    private String name;
    private Long actId;
    private Long couponId;
    private Byte commented;
    
    // 订单信息（通过订单ID关联）
    private Long shopId;  // 店铺ID，从订单中获取
    private Long validQuantity;  // 有效数量（未退货换货的数量）
}


