//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.payment.domain.bo.Channel;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Channel.class})
@Getter
public class SimpleChannelVo {
    @Setter
    private Long id;
    @Setter
    private String name;
    @Setter
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
    @Setter
    private Byte status;

    public void setBeginTime(Instant beginTime) {
        if (null != beginTime) {
            this.beginTime = beginTime.atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        }
    }

    public void setEndTime(Instant endTime) {
        if (null != endTime) {
            this.endTime = endTime.atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        }
    }

}
