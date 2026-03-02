package cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "logistics_contract")
public class ContractPo {
    @Id
    @Column(name = "id", columnDefinition = "int UNSIGNED not null")
    private Long id;

    @Column(name = "logistics_id", columnDefinition = "int UNSIGNED not null")
    private Long logisticsId;

    @Size(max = 128)
    @NotNull
    @Column(name = "secret", nullable = false, length = 128)
    private String secret;

    @Size(max = 128)
    @Column(name = "creator", length = 128)
    private String creator;

    @Size(max = 128)
    @Column(name = "modifier", length = 128)
    private String modifier;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "gmt_create", nullable = false)
    private Instant gmtCreate;

    @Column(name = "gmt_modified")
    private Instant gmtModified;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "invalid", nullable = false)
    private Byte invalid;

    @NotNull
    @ColumnDefault("1000")
    @Column(name = "priority", nullable = false)
    private Integer priority;

    @Size(max = 64)
    @Column(name = "account", length = 64)
    private String account;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "begin_time", nullable = false)
    private Instant beginTime;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Column(name = "quota")
    private Integer quota;

    @Column(name = "shop_id", columnDefinition = "int UNSIGNED not null")
    private Long shopId;

    @Column(name = "warehouse_id", columnDefinition = "int UNSIGNED")
    private Long warehouseId;

    @Column(name = "contract_region_id", columnDefinition = "int UNSIGNED")
    private Long contractRegionId;

}