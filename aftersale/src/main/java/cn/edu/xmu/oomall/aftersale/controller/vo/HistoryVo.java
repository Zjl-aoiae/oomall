//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.controller.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.aftersale.dao.bo.History;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 售后轨迹VO
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@CopyFrom({History.class})
public class HistoryVo {
    private Long id;
    private Long aftersaleId;
    private String operator;
    private LocalDateTime operateTime;
    private String content;
    private Byte status;

    public HistoryVo(History history) {
        this.id = history.getId();
        this.aftersaleId = history.getAftersaleId();
        this.operator = history.getCreatorName();
        this.operateTime = history.getGmtCreate();
        this.content = history.getContent();
    }
}


