//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.service.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Shop.class})
@Getter
public class ShopVo {
    @Setter
    private Long id;
    @Setter
    private String name;
    @Setter
    private Long deposit;
    @Setter
    private Long depositThreshold;
    @Setter
    private Byte status;
    @Setter
    private ConsigneeVo consigneeVo;
    @Setter
    private Integer freeThreshold;
    @Setter
    private String creator;
    @Setter
    private String modifier;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;

    public void setGmtCreate(Instant gmtCreate){
        this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
    }

    public void setGmtModified(Instant gmtModified){
         this.gmtModified = gmtModified != null ?
             LocalDateTime.ofInstant(gmtModified, ZoneId.systemDefault()) : null;
    }

    public ShopVo(Shop shop){
        super();
        CloneFactory.copy(this, shop);
        this.consigneeVo = ConsigneeVo.builder().regionId(shop.getRegionId()).address(shop.getAddress()).mobile(shop.getMobile()).name(shop.getConsignee()).build();
    }
}
