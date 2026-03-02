//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.payment.domain.bo.Channel;
import cn.edu.xmu.oomall.payment.domain.bo.PayTrans;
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
public class RefundTransVo {
    @Setter
    private Long id;
    @Setter
    private String outNo;
    @Setter
    private String transNo;
    @Setter
    private Long amount;

    private LocalDateTime successTime;

    private SimpleChannelVo channel;
    @Setter
    private Byte status;
    @Setter
    private String userReceivedAccount;
    @Setter
    private String creator;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
    @Setter
    private String modifier;

    private SimpleTransVo payTrans;



    /**
     * @author shitijian
     */
    public void setGmtCreate(Instant gmtCreate) {
        if (gmtCreate != null) {
            this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    /**
     * @author shitijian
     */
    public void setGmtModified(Instant gmtModified) {

        if (gmtModified != null) {
            this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }else{
            this.gmtModified = null;
        }
    }

    /**
     * @author shitijian
     */
    public void setSuccessTime(Instant successTime){
        if (successTime != null) {
            this.successTime = LocalDateTime.ofInstant(successTime, LocaleContextHolder.getTimeZone().toZoneId());
        }
    }

    public void setChannel(Channel channel){
        this.channel = CloneFactory.copy(new SimpleChannelVo(), channel);
    }

    public void setPayTrans(PayTrans trans){
        this.payTrans = CloneFactory.copy(new SimpleTransVo(), trans);
    }
}
