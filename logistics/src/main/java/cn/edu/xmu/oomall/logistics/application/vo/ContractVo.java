package cn.edu.xmu.oomall.logistics.application.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.oomall.logistics.domain.bo.Contract;
import cn.edu.xmu.oomall.logistics.domain.bo.Logistics;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@CopyFrom(Contract.class)
public class ContractVo {
    private Long id;
    private IdNameTypeVo logistics;
    private Byte invalid;
    private String account;
    private Instant beginTime;
    private Instant endTime;
    private Integer priority;
    private Integer quota;
    private Instant gmtCreate;
    private Instant gmtModified;
    private String creator;
    private String modifier;
    public void setLogistics(Logistics logistics)
    {
        this.logistics= IdNameTypeVo.builder().name(logistics.getName()).build();
    }
}
