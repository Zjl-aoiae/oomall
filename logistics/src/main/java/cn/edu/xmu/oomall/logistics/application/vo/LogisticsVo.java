package cn.edu.xmu.oomall.logistics.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.logistics.domain.bo.Logistics;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyFrom({Logistics.class})
public class LogisticsVo {
    private Long id;

    private String name;

    private String appId;

    private String appAccount;

    private String snPattern;

    private String secret;

    private String logisticsClass;

    private String creator;

    private Instant gmtCreate;

    private Instant gmtModified;

    private String modifier;
}
