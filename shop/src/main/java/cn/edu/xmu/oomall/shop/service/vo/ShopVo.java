//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.service.vo;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
public class ShopVo {
    private Long id;
    private String name;
    private Long deposit;
    private Long depositThreshold;
    private Byte status;
    private String consignee;
    private String address;
    private String mobile;
    private Long regionId;
    private Integer freeThreshold;
    private String creator;
    private String modifier;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;

    public void setGmtCreate(Instant gmtCreate){
        this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
    }

    public void setGmtModified(Instant gmtModified){
        this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
    }

    public ShopVo(Shop shop){
        super();
        this.id = shop.getId();
        this.name = shop.getName();
        this.deposit = shop.getDeposit();
        this.depositThreshold = shop.getDepositThreshold();
        this.status = shop.getStatus();
        this.consignee = shop.getConsignee();
        this.address = shop.getAddress();
        this.mobile = shop.getMobile();
        this.regionId = shop.getRegionId();
        this.freeThreshold = shop.getFreeThreshold();
        this.creator = shop.getCreator();
        this.modifier = shop.getModifier();
        this.setGmtCreate(shop.getGmtCreate());
        this.setGmtModified(shop.getGmtModified());
    }

    public ConsigneeVo getConsignee() {
        return ConsigneeVo.builder().regionId(this.regionId).address(this.address).mobile(this.mobile).name(this.consignee).build();
    }

    public void setConsignee(String consignee) {
        this.consignee = consignee;
    }
}
