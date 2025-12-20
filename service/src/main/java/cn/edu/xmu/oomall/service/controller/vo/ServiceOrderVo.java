//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.controller.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 服务单详情VO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@CopyFrom({ServiceOrder.class})
public class ServiceOrderVo {
    private Long id;
    private Long maintainerId;
    private Long shopId;
    private Long productId;
    private String serialNo;
    private Byte type;
    private String description;
    private Long regionId;
    private String address;
    private String consignee;
    private String mobile;
    private Byte status;
    private String result;
    private String maintainerName;
    private String maintainerMobile;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
    private ConsigneeVo consigneeVo;

    public ServiceOrderVo(ServiceOrder serviceOrder) {
        this.id = serviceOrder.getId();
        this.maintainerId = serviceOrder.getMaintainerId();
        this.shopId = serviceOrder.getShopId();
        this.productId = serviceOrder.getProductId();
        this.serialNo = serviceOrder.getSerialNo();
        this.type = serviceOrder.getType();
        this.description = serviceOrder.getDescription();
        this.regionId = serviceOrder.getRegionId();
        this.address = serviceOrder.getAddress();
        this.consignee = serviceOrder.getConsignee();
        this.mobile = serviceOrder.getMobile();
        this.status = serviceOrder.getStatus();
        this.result = serviceOrder.getResult();
        this.maintainerName = serviceOrder.getMaintainerName();
        this.maintainerMobile = serviceOrder.getMaintainerMobile();
        this.gmtCreate = serviceOrder.getGmtCreate();
        this.gmtModified = serviceOrder.getGmtModified();
        
        if (serviceOrder.getRegionId() != null || serviceOrder.getAddress() != null 
            || serviceOrder.getConsignee() != null || serviceOrder.getMobile() != null) {
            this.consigneeVo = new ConsigneeVo();
            this.consigneeVo.setRegionId(serviceOrder.getRegionId());
            this.consigneeVo.setAddress(serviceOrder.getAddress());
            this.consigneeVo.setName(serviceOrder.getConsignee());
            this.consigneeVo.setMobile(serviceOrder.getMobile());
        }
    }
}

