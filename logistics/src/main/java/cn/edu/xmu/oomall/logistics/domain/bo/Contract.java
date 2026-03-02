package cn.edu.xmu.oomall.logistics.domain.bo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.clonefactory.CopyNotNullTo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.logistics.domain.ExpressRepository;
import cn.edu.xmu.oomall.logistics.domain.logistics.retObj.PostCreatePackageAdaptorDto;
import cn.edu.xmu.oomall.logistics.domain.logistics.LogisticsAdaptorFactory;
import cn.edu.xmu.oomall.logistics.domain.LogisticsRepository;

import cn.edu.xmu.oomall.logistics.domain.logistics.LogisticsAdaptor;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.ContractPo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author fan ninghan
 * 2023-dng3-008
 */
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString(callSuper = true, doNotUseGetters = true)
@Slf4j
@CopyFrom({ContractPo.class})
@CopyNotNullTo({ContractPo.class})
public class Contract implements Serializable {
    public static Byte VALID = 0;
    public static Byte INVALID = 1;

    @Setter
    @Getter
    private Long id;

    /**
     * 创建者
     */
    @Setter
    @Getter
    private String creator;

    /**
     * 修改者
     */
    @Setter
    @Getter
    private String modifier;

    /**
     * 创建时间
     */
    @Setter
    @Getter
    private Instant gmtCreate;

    /**
     * 修改时间
     */
    @Setter
    @Getter
    private Instant gmtModified;

    @Getter
    @Setter
    private Long logisticsId;

    @Getter
    @Setter
    private Long warehouseId;

    @JsonIgnore
    @ToString.Exclude
    @Setter
    private LogisticsRepository logisticsRepository;

    @JsonIgnore
    @ToString.Exclude
    @Setter
    private Logistics logistics;

    public Logistics getLogistics(){
        if (Objects.isNull(this.logistics) && Objects.nonNull(this.logisticsRepository)){
            this.logistics = this.logisticsRepository.findById(this.logisticsId);
        }
        return this.logistics;
    }

    @ToString.Exclude
    @JsonIgnore
    @Setter
    private ExpressRepository expressRepository;

    @ToString.Exclude
    @JsonIgnore
    private LogisticsAdaptor logisticsAdaptor;

    public void setLogisticsAdaptor(LogisticsAdaptorFactory factory) throws RuntimeException{
        this.logisticsAdaptor = factory.createAdaptor(this.getLogistics());
    }

    public Express createExpress(Long shopId, Express express, UserToken user){
        express.setShopId(shopId);
        express.setStatus(Express.UNSHIPPED);
        log.debug("createExpress: logisticsAdaptor = {}", logisticsAdaptor);
        PostCreatePackageAdaptorDto adaptorDto = this.logisticsAdaptor.createPackage(this, express);
        if (adaptorDto.getBillCode() != null) {
            express.setBillCode(adaptorDto.getBillCode());
        }
        this.expressRepository.insert(express, user);
        log.debug("createExpress: dto = {}", adaptorDto);
        return express;
    }

    //假设account为属性
    @Setter
    @Getter
    private String account;

    @Setter
    @Getter
    private Long shopId;

    @Setter
    @Getter
    private String secret;

    @Setter
    @Getter
    private Byte invalid;

    @Setter
    @Getter
    private Instant beginTime;

    @Setter
    @Getter
    private Instant endTime;

    @Setter
    @Getter
    private Integer priority;

    @Setter
    @Getter
    private Integer quota;
}
