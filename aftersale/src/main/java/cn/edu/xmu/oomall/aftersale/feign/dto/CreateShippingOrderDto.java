package cn.edu.xmu.oomall.aftersale.feign.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateShippingOrderDto {
    private Long shopLogisticId;
    private SenderDTO sender;
    private DeliveryDTO delivery;

    // 全参构造函数
    public CreateShippingOrderDto(Long shopLogisticId, SenderDTO sender, DeliveryDTO delivery) {
        this.shopLogisticId = shopLogisticId;
        this.sender = sender;
        this.delivery = delivery;
    }

    @Data
    @NoArgsConstructor
    public static class SenderDTO {
        private String name;
        private String mobile;
        private Integer regionId;
        private String address;
    }

    @Data
    @NoArgsConstructor
    public static class DeliveryDTO {
        private String name;
        private String mobile;
        private Integer regionId;
        private String address;
    }
}