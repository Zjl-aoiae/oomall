//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.payment.domain.bo.Account;
import cn.edu.xmu.oomall.payment.domain.bo.Channel;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.context.i18n.LocaleContextHolder;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 */
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Account.class})
@Getter
public class FullAccountVo {
    @Setter
    private Long id;
    /**
     * 子商户号
     */
    @Setter
    private String subMchid;
    /**
     * 状态
     */
    @Setter
    private Byte status;
    /**
     * 支付渠道
     */
    private SimpleChannelVo channel;

    @Setter
    private String creator;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    @Setter
    private String modifier;

    /**
     * @author shitijian
     */
    public void setGmtCreate(Instant gmtCreate){
        if (gmtCreate != null) {
            this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    /**
     * @author shitijian
     */
    public void setGmtModified(Instant gmtModified){
        if (gmtModified != null) {
            this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }else{
            this.gmtModified = null;
        }
    }


    public void setChannel(Channel channel){
        this.channel = CloneFactory.copy(new SimpleChannelVo(), channel);
    }

}
