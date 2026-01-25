//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.oomall.freight.domain.bo.Shop;
import com.fasterxml.jackson.annotation.JsonInclude;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import lombok.Data;

import java.time.LocalDateTime;

/**
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Shop.class})
@Data
public class ShopVo {
    private Long id;
    private String name;
    private Long deposit;
    private Long depositThreshold;
    private Byte status;
    private Long regionId;
    private String address;
    private String consignee;
    private String mobile;
    private Integer freeThreshold;
    private IdNameTypeVo creator;
    private IdNameTypeVo modifier;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
}
