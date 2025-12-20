//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 售后单详情VO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@CopyFrom({Aftersale.class})
public class AftersaleVo {
    private Long id;
    private String aftersaleSn;
    private Long orderItemId;
    private Byte type;
    private Long quantity;
    private String reason;
    @CopyFrom.Exclude({Aftersale.class})
    private ConsigneeVo consignee;
    private Byte status;
    private String conclusion;
    @CopyFrom.Exclude({Aftersale.class})
    private LocalDateTime createTime;
    @CopyFrom.Exclude({Aftersale.class})
    private LocalDateTime updateTime;

    public AftersaleVo(Aftersale aftersale) {
        this.id = aftersale.getId();
        this.aftersaleSn = aftersale.getAftersaleSn();
        this.orderItemId = aftersale.getOrderItemId();
        this.type = aftersale.getType();
        this.quantity = aftersale.getQuantity();
        this.reason = aftersale.getReason();
        this.status = aftersale.getStatus();
        this.conclusion = aftersale.getConclusion();
        this.createTime = aftersale.getGmtCreate();
        this.updateTime = aftersale.getGmtModified();
        if (aftersale.getRegionId() != null || aftersale.getAddress() != null ||
                aftersale.getConsignee() != null || aftersale.getMobile() != null) {
            this.consignee = new ConsigneeVo();
            this.consignee.setRegionId(aftersale.getRegionId());
            this.consignee.setAddress(aftersale.getAddress());
            this.consignee.setName(aftersale.getConsignee());
            this.consignee.setMobile(aftersale.getMobile());
        }
    }
}

