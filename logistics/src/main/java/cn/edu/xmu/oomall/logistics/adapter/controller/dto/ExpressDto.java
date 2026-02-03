package cn.edu.xmu.oomall.logistics.adapter.controller.dto;

import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.oomall.logistics.dao.bo.Express;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 2023-dgn3-009
 *
 * @author huangzian
 */
@NoArgsConstructor
@Data
@CopyTo(Express.class)
public class ExpressDto {

    /**
     * contractId
     */
    @JsonProperty("contractId")
    @NotNull(message = "{Logistics.Logistics_Contract_Id_Null}")
    private Long contractId;

    /**
     * payMethod (1:寄方付 2:收方付)
     */
    @JsonProperty("payMethod")
    @NotNull(message = "{Logistics.Pay_Method_Null}")
    private Integer payMethod;

    /**
     * address (Consignee)
     * 根据 payMethod 决定是寄件人还是收件人
     */
    @JsonProperty("address")
    @NotNull(message = "{Logistics.Address_Info_Null}")
    private ContactsInfo address;

    /**
     * cargoDetails (PackageItem 列表)
     */
    @JsonProperty("cargoDetails")
    private List<PackageItemDto> cargoDetails;

    @NoArgsConstructor
    @Data
    public static class ContactsInfo {
        @JsonProperty(value = "name")
        @NotBlank(message = "{Logistics.Contacts_Name_Null}")
        private String name;

        @JsonProperty(value = "mobile")
        @NotBlank(message = "{Logistics.Contacts_Mobile_Null}")
        private String mobile;

        @JsonProperty(value = "regionId")
        @NotNull(message = "{Logistics.Contacts_RegionId_Null}")
        private Long regionId;

        @JsonProperty(value = "address")
        @NotBlank(message = "{Logistics.Contacts_Address_Null}")
        private String address;
    }

    @NoArgsConstructor
    @Data
    public static class PackageItemDto {
        private Long id;
        private String name;
        private Integer count;
        private String unit;
        private Long weight;
        private Long amount;
    }
}