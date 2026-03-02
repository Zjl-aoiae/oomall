//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.payment.domain.bo.Channel;
import cn.edu.xmu.oomall.payment.domain.bo.PayTrans;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({PayTrans.class})
@Getter
public class PayTransVo {

    @Setter
    private Long id;

    @Setter
    private String outNo;

    @Setter
    private String transNo;

    @Setter
    private Long amount;

    private LocalDateTime successTime;

    @Setter
    private String prepayId;

    private SimpleChannelVo channel;

    @Setter
    private Byte status;

    private LocalDateTime timeBegin;

    private LocalDateTime timeExpire;

    @Setter
    private String creator;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    @Setter
    private String modifier;

    // 增加判空逻辑
    public void setSuccessTime(Instant successTime) {
        if (successTime != null) {
            this.successTime = LocalDateTime.ofInstant(successTime, LocaleContextHolder.getTimeZone().toZoneId());
        } else {
            this.successTime = null;
        }
    }

    //增加判空逻辑
    public void setTimeBegin(Instant timeBegin) {
        if (timeBegin != null) {
            this.timeBegin = LocalDateTime.ofInstant(timeBegin, LocaleContextHolder.getTimeZone().toZoneId());
        } else {
            this.timeBegin = null;
        }
    }

    // 增加判空逻辑
    public void setTimeExpire(Instant timeExpire) {
        if (timeExpire != null) {
            this.timeExpire = LocalDateTime.ofInstant(timeExpire, LocaleContextHolder.getTimeZone().toZoneId());
        } else {
            this.timeExpire = null;
        }
    }

    // 增加判空逻辑
    public void setGmtCreate(Instant gmtCreate) {
        if (gmtCreate != null) {
            this.gmtCreate = LocalDateTime.ofInstant(gmtCreate, LocaleContextHolder.getTimeZone().toZoneId());
        } else {
            this.gmtCreate = null;
        }
    }

    // 增加判空逻辑
    public void setGmtModified(Instant gmtModified) {
        if (gmtModified != null) {
            this.gmtModified = LocalDateTime.ofInstant(gmtModified, LocaleContextHolder.getTimeZone().toZoneId());
        } else {
            this.gmtModified = null;
        }
    }

    public void setChannel(Channel channel) {
        this.channel = CloneFactory.copy(new SimpleChannelVo(), channel);
    }
}