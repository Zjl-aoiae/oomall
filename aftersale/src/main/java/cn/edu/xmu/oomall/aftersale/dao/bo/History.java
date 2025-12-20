//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.dao.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.oomall.aftersale.mapper.po.HistoryPo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 售后轨迹业务对象
 */
@ToString(callSuper = true, doNotUseGetters = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({HistoryPo.class})
@CopyTo({HistoryPo.class})
public class History implements Serializable {

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private Long aftersaleId;

    @Getter
    @Setter
    private String content;

    @Getter
    @Setter
    private Long creatorId;

    @Getter
    @Setter
    private String creatorName;

    @Getter
    @Setter
    private Long modifierId;

    @Getter
    @Setter
    private String modifierName;

    @Getter
    @Setter
    private LocalDateTime gmtCreate;

    @Getter
    @Setter
    private LocalDateTime gmtModified;
}


