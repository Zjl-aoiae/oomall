//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.shop.service.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.shop.dao.bo.Shop;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Shop.class})
@NoArgsConstructor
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
    private ConsigneeVo consignee;
    @Setter
    private Integer freeThreshold;
    @Setter
    private String creator;
    @Setter
    private String modifier;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;

    public void setGmtCreate(Instant gmtCreate){
        if (gmtCreate != null) {
            this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    public void setGmtModified(Instant gmtModified){
        if (gmtModified != null) {
            this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    /**
     * 设置联系人信息（CloneFactory调用，接收String参数）
     */
    public void setConsignee(String consignee) {
        // CloneFactory会调用此方法，但我们需要在Service中手动设置ConsigneeVo
    }

    /**
     * 设置联系人信息（Service调用，接收ConsigneeVo参数）
     */
    public void setConsignee(ConsigneeVo consignee) {
        this.consignee = consignee;
    }

    public void setAddress(String address) {
        // 为CloneFactory预留
    }

    public void setMobile(String mobile) {
        // 为CloneFactory预留
    }

    public void setRegionId(Long regionId) {
        // 为CloneFactory预留
    }
}
