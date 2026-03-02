package cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 合同-地区关联关系PO
 * @author shitijian
 */
@Getter
@Setter
@Entity
@Table(name = "logistics_contract_region_rel")
public class ContractRegionRelPo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "contract_id", nullable = false)
    private Long contractId;

    @Column(name = "region_id", nullable = false)
    private Long regionId;
}
