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
 * 简单服务单VO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@CopyFrom({ServiceOrder.class})
public class SimpleServiceOrderVo {
    private Long id;
    private Byte type;
    private String description;
    private Byte status;
    private LocalDateTime gmtCreate;

    public SimpleServiceOrderVo(ServiceOrder serviceOrder) {
        this.id = serviceOrder.getId();
        this.type = serviceOrder.getType();
        this.description = serviceOrder.getDescription();
        this.status = serviceOrder.getStatus();
        this.gmtCreate = serviceOrder.getGmtCreate();
    }
}

