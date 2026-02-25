package cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa;

import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.ContractRegionRelPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 合同-地区关联关系Mapper
 * @author shitijian
 */
@Repository
public interface ContractRegionRelPoMapper extends JpaRepository<ContractRegionRelPo, Long> {
    boolean existsByContractIdAndRegionId(Long contractId, Long regionId);

    ContractRegionRelPo findByContractIdAndRegionId(Long contractId, Long regionId);

    List<ContractRegionRelPo> findAllByContractId(Long contractId);
}
