//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application.vo;

import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.WeightThresholdPo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 重量运费模版 VO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeightTemplateVo {
    private Long id;
    private Integer unit;
    private Integer firstWeight;
    private Long firstWeightFreight;
    private List<WeightThresholdPo> thresholds;
    private List<SimpleIdNameVo> regions;
    private String creator;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
    private String modifier;
    
    public void setGmtCreate(Instant gmtCreate) {
        if (gmtCreate != null) {
            this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    public void setGmtModified(Instant gmtModified) {
        if (gmtModified != null) {
            this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }
}
