//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.payment.domain.bo.*;
import lombok.*;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

@NoArgsConstructor
@CopyFrom({RefundTrans.class, PayTrans.class})
@Getter
public class SimpleTransVo {
    @Setter
    private Long id;
    @Setter
    private String outNo;
    @Setter
    private String transNo;
    @Setter
    private Long amount;
    @Setter
    private Byte status;
    private LocalDateTime successTime;
    private SimpleChannelVo chanel;

    public void setSuccessTime(Instant successTime){
        if (null != successTime) {
            this.successTime = successTime.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    public void setChanel(Channel channel){
        this.chanel = CloneFactory.copy(new SimpleChannelVo(), channel);
    }
}
