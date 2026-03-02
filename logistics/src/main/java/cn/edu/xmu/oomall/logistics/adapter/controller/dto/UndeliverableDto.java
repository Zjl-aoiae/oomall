package cn.edu.xmu.oomall.logistics.adapter.controller.dto;

import cn.edu.xmu.javaee.core.clonefactory.CopyTo;
import cn.edu.xmu.oomall.logistics.domain.bo.Undeliverable;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

/**
 * @author fan ninghan
 * 2023-dng3-008
 */
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@CopyTo({Undeliverable.class})
public class UndeliverableDto {
    @NotBlank(message = "开始时间不能为空")
    @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME)
    private Instant beginTime;

    @NotBlank(message = "结束时间不能为空")
    @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME)
    private Instant endTime;

    public Instant getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Instant beginTime) {
        this.beginTime = beginTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }
}
