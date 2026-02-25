package cn.edu.xmu.oomall.logistics.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.ContractRegionRelPoMapper;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.ContractRegionRelPo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ContractRegionRepository {

    private final ContractRegionRelPoMapper contractRegionRelPoMapper;

    public boolean existsByContractIdAndRegionId(Long contractId, Long regionId) {
        return this.contractRegionRelPoMapper.existsByContractIdAndRegionId(contractId, regionId);
    }

    public void insert(Long contractId, Long regionId, UserToken user) {
        ContractRegionRelPo po = new ContractRegionRelPo();
        po.setContractId(contractId);
        po.setRegionId(regionId);
        this.contractRegionRelPoMapper.save(po);
    }

    public void deleteByContractIdAndRegionId(Long contractId, Long regionId) {
        ContractRegionRelPo po = this.contractRegionRelPoMapper.findByContractIdAndRegionId(contractId, regionId);
        if (po != null) {
            this.contractRegionRelPoMapper.deleteById(po.getId());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST);
        }
    }

    public List<Long> findRegionIdsByContractId(Long contractId) {
        return this.contractRegionRelPoMapper.findAllByContractId(contractId).stream()
                .map(ContractRegionRelPo::getRegionId)
                .toList();
    }
}
