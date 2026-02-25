package cn.edu.xmu.oomall.logistics.application.vo;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 合同详情视图对象
 * @author shitijian
 */
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class ContractDetailVo {
    private Long id;
    private IdNameTypeVo logistics;
    private Byte invalid;
    private String account;
    private LocalDateTime beginTime;
    private LocalDateTime endTime;
    private Integer priority;
    private Integer quota;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
    private String creator;
    private String modifier;
    private List<IdNameTypeVo> regions;
}
