package cn.edu.xmu.oomall.logistics.adapter.controller.dto;

import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.oomall.logistics.dao.bo.WarehouseRegion;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author 37220222203558
 *         2024-dsg116
 */

@NoArgsConstructor
@Data
@CopyTo(WarehouseRegion.class)
public class WarehouseRegionDto {
    @NotNull(groups = NewGroup.class, message = "{Logistics.BeginTime_Null}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime beginTime;

    @NotNull(groups = NewGroup.class, message = "{Logistics.EndTime_Null}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endTime;
}
