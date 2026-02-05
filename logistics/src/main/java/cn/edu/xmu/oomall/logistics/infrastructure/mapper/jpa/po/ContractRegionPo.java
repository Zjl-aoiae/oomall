package cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "logistics_contract_region")
public class ContractRegionPo {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "region_id", nullable = false)
    private Long regionId;

}