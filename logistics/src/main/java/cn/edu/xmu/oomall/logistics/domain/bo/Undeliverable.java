package cn.edu.xmu.oomall.logistics.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.model.OOMallObject;
import cn.edu.xmu.oomall.logistics.adapter.controller.dto.UndeliverableDto;
import cn.edu.xmu.oomall.logistics.domain.LogisticsRepository;
import cn.edu.xmu.oomall.logistics.domain.openfeign.RegionRepository;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.UndeliverablePo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 2024-dsg-112
 *
 * @author Hao Chen
 * 不可送达地区bo对象
 */
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
@CopyFrom({UndeliverablePo.class})
@CopyNotNullTo({UndeliverablePo.class})
public class Undeliverable implements Serializable {

    @Getter
    @Setter
    private Long id;

    /**
     * 创建者
     */
    @Getter
    @Setter
    private String creator;

    /**
     * 修改者
     */
    @Getter
    @Setter
    private String modifier;

    /**
     * 创建时间
     */
    @Getter
    @Setter
    private Instant gmtCreate;

    /**
     * 修改时间
     */
    @Getter
    @Setter
    private Instant gmtModified;

    @Setter
    @JsonIgnore
    @ToString.Exclude
    private RegionRepository regionRepository;

    @Getter
    @Setter
    private Long regionId;

    @JsonIgnore
    @ToString.Exclude
    private Region region;

    public Region getRegion() {
        if (Objects.isNull(this.region) && Objects.nonNull(this.regionRepository)) {
            this.region = this.regionRepository.findById(this.regionId);
        }
        return this.region;
    }

    @Getter
    @Setter
    private Instant beginTime;

    @Getter
    @Setter
    private Instant endTime;

    @Setter
    @JsonIgnore
    @ToString.Exclude
    private LogisticsRepository logisticsRepository;

    @Getter
    @Setter
    private Long logisticsId;

    @ToString.Exclude
    @JsonIgnore
    private Logistics logistics;

    public Logistics getLogistics() {
        if (Objects.isNull(this.logistics) && Objects.nonNull(this.logisticsRepository)) {
            this.logistics = this.logisticsRepository.findById(this.logisticsId);
        }
        return this.logistics;
    }
}
