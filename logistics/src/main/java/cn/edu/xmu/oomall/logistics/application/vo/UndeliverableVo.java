package cn.edu.xmu.oomall.logistics.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.oomall.logistics.domain.bo.Region;
import cn.edu.xmu.oomall.logistics.domain.bo.Undeliverable;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * @author fan ninghan
 * 2023-dng3-008
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@CopyFrom({Undeliverable.class})
@Data
public class UndeliverableVo {

    private Long id;

    private Region region;

    private Instant beginTime;

    private Instant endTime;

    private String creator;

    private String modifier;

    private Instant gmtCreate;

    private Instant gmtModified;

}
