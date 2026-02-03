package cn.edu.xmu.oomall.logistics.adapter.controller.dto;

import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.oomall.logistics.dao.bo.Contract;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@NoArgsConstructor
@Data
@CopyTo(Contract.class)
public class ContractDto {
    private String account;
    private String secret;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @NotNull(message = "{Logistics.Express_BeginTime_Null}")
    private LocalDateTime beginTime;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @NotNull(message = "{Logistics.Express_EndTime_Null}")
    private LocalDateTime endTime;
    @NotNull(message = "{Logistics.Express_Priority_Null}", groups = NewGroup.class)
    private Integer priority;
    @NotNull(message = "{Logistics.Express_Quota_Null}")
    private Integer quota;
}
