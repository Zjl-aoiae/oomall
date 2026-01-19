//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.payment.domain.bo.RefundTrans;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({RefundTrans.class})
@Getter
public class SimpleRefundVo {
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
    @Setter
    private String userReceivedAccount;
    private LocalDateTime successTime;

    public void setSuccessTime(Instant successTime) {
        if (null != successTime) {
            this.successTime = LocalDateTime.ofInstant(successTime, LocaleContextHolder.getTimeZone().toZoneId());
        }
    }
}
