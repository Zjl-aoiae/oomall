//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.infrastructure.openfeign.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建物流单DTO（用于调用物流模块）
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CreateExpressDto {

    @JsonProperty(value = "shopLogisticId")
    private Long shopLogisticId;

    @JsonProperty(value = "goodsType")
    private String goodsType;

    @JsonProperty(value = "weight")
    private Long weight;

    @JsonProperty(value = "payMethod")
    private Integer payMethod;

    @JsonProperty(value = "sender")
    private ContactsInfo sender;

    @JsonProperty(value = "delivery")
    private ContactsInfo delivery;

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class ContactsInfo {
        @JsonProperty(value = "name")
        private String name;

        @JsonProperty(value = "mobile")
        private String mobile;

        @JsonProperty(value = "regionId")
        private Long regionId;

        @JsonProperty(value = "address")
        private String address;
    }
}

