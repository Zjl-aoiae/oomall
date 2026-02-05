package cn.edu.xmu.oomall.logistics.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import java.time.LocalDateTime;

/**
 * @author 37220222203558
 * 2024-dsg-116
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ConsigneeVo {

    private String name;
    private String address;
    private IdNameTypeVo region;
    private String senderName;
    private String senderMobile;
}
