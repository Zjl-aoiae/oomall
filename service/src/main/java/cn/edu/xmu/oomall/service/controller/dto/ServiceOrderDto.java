package cn.edu.xmu.oomall.service.controller.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ServiceOrderDto {
    private Integer type;
    private ConsigneeDTO consignee;

    // 带参数的构造函数
    public ServiceOrderDto(Integer type, String name, String mobile, String address, Integer regionId) {
        this.type = type;
        this.consignee = new ConsigneeDTO();
        this.consignee.setName(name);
        this.consignee.setMobile(mobile);
        this.consignee.setAddress(address);
        this.consignee.setRegionId(regionId);
    }

    @Data
    public static class ConsigneeDTO {
        private String name;
        private String mobile;
        private String address;
        private Integer regionId;
    }
}