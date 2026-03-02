package cn.edu.xmu.oomall.logistics.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.LogisticsPo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;

/**
 * @author fan ninghan
 * 2023-dng3-008
 */

@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString(doNotUseGetters = true)
@CopyFrom({LogisticsPo.class})
@CopyNotNullTo({LogisticsPo.class})
@Data
public class Logistics implements Serializable {
    private Long id;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 修改者
     */
    private String modifier;

    /**
     * 创建时间
     */
    private Instant gmtCreate;

    /**
     * 修改时间
     */
    private Instant gmtModified;

    private String name;

    private String appId;

    private String appAccount;

    private String snPattern;

    private String secret;

    private String logisticsClass;
}
