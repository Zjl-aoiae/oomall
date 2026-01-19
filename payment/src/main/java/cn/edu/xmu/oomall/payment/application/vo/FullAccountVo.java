//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.payment.application.vo;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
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

    private IdNameTypeVo creator;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    private IdNameTypeVo modifier;

    public void setGmtCreate(Instant gmtCreate){
        if (null != gmtCreate) {
            this.gmtCreate = gmtCreate.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }

    public void setGmtModified(Instant gmtModified){
        if (null != gmtModified) {
            this.gmtModified = gmtModified.atZone(LocaleContextHolder.getTimeZone().toZoneId()).toLocalDateTime();
        }
    }


    public void setChannel(Channel channel){
        this.channel = CloneFactory.copy(new SimpleChannelVo(), channel);
    }

    /**
     * 设置创建者，将String类型的creator转换为IdNameTypeVo
     */
    public void setCreator(String creator) {
        if (creator != null) {
            this.creator = IdNameTypeVo.builder().name(creator).build();
        }
    }

    /**
     * 设置修改者，将String类型的modifier转换为IdNameTypeVo
     */
    public void setModifier(String modifier) {
        if (modifier != null) {
            this.modifier = IdNameTypeVo.builder().name(modifier).build();
        }
    }

}
