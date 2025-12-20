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
 * 简单售后单VO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@CopyFrom({Aftersale.class})
public class SimpleAftersaleVo {
    private Long id;
    private String aftersaleSn;
    private Byte type;
    private Long quantity;
    private String reason;
    private Byte status;
    private LocalDateTime createTime;

    public SimpleAftersaleVo(Aftersale aftersale) {
        this.id = aftersale.getId();
        this.aftersaleSn = aftersale.getAftersaleSn();
        this.type = aftersale.getType();
        this.quantity = aftersale.getQuantity();
        this.reason = aftersale.getReason();
        this.status = aftersale.getStatus();
        this.createTime = aftersale.getGmtCreate();
    }
}


