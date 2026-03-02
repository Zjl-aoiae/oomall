package cn.edu.xmu.oomall.logistics.application;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.logistics.application.vo.ContractDetailVo;
import cn.edu.xmu.oomall.logistics.domain.ContractRepository;
import cn.edu.xmu.oomall.logistics.domain.ContractRegionRepository;
import cn.edu.xmu.oomall.logistics.domain.bo.Contract;
import cn.edu.xmu.oomall.logistics.domain.openfeign.RegionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.List;

/**
 * @author fan ninghan
 * 2023-dng3-008
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class ContractService {
    private final ContractRepository contractRepository;
    private final ContractRegionRepository contractRegionRepository;
    private final RegionRepository regionRepository;

    /**
     * 新增商铺的物流合作
     *
     */
    public Contract addContract(Contract contract, UserToken user){
        contract.setInvalid(Contract.VALID);
        Contract bo= contractRepository.insert(contract,user);
        bo= contractRepository.findById(bo.getShopId(),bo.getId());
        return bo;
    }

    /**
     * 暂停或者恢复商铺的物流合作
     *
     */
    public void resumeAndSuspendContract(Long shopId, Long id, UserToken user, Byte invalid){
        Contract bo= contractRepository.findById(shopId,id);
        if(bo.getInvalid().equals(invalid))
            throw new BusinessException(ReturnNo.STATENOTALLOW, String.format(ReturnNo.STATENOTALLOW.getMessage(), "物流合同", id,invalid));
        bo.setInvalid(invalid);
        contractRepository.update(bo,user);
    }

    /**
     * 修改商铺的物流合作
     *
     */
    public void modifyContract(Long shopId, Long id, UserToken user, Contract contract){
        Contract bo= contractRepository.findById(shopId,id);
        contractRepository.update(contract, user);
    }

    /**
     * 取消商铺的物流合作
     *
     */
    public void deleteContract(Long shopId, Long id, UserToken user){
        // find原因：检查shopId与shopLogisticsId是否匹配
        contractRepository.findById(shopId,id);
        contractRepository.deleteContract(shopId,id);
    }

    /**
     * 2024-dsg-115
     * 获得仓库物流合同
     * @author liboyang
     *
     * @param shopId
     * @param warehouseId
     * @param page
     * @param pageSize
     * @return
     */
    public List<Contract> getContractsByWareHouseId(Long shopId, Long warehouseId, Integer page, Integer pageSize) {
        return contractRepository.retrieveByWareHouseId(shopId,warehouseId,page, pageSize);
    }

    /**
     * 商户新增合同配送地区
     * @author shitijian
     */
    public void addContractRegion(Long shopId, Long contractId, Long regionId, UserToken user) {
        // 检查合同存在且资源域可访问
        contractRepository.findById(shopId, contractId);
        // 检查地区存在
        regionRepository.findById(regionId);
        // 重复检查：重复返回997
        if (contractRegionRepository.existsByContractIdAndRegionId(contractId, regionId)) {
            throw new BusinessException(ReturnNo.FREIGHT_WAREHOUSEREGION_EXIST);
        }
        contractRegionRepository.insert(contractId, regionId, user);
    }

    /**
     * 商户或管理员取消合同中某个地区的配送
     * @author shitijian
     */
    public void deleteContractRegion(Long shopId, Long contractId, Long regionId, UserToken user) {
        // 删除前做存在性和资源域检查；管理员使用PLATFORM可跨店铺删除
        contractRepository.findById(shopId, contractId);
        contractRegionRepository.deleteByContractIdAndRegionId(contractId, regionId);
    }

    /**
     * 获得月结合同详情
     * @author shitijian
     */
    public ContractDetailVo getContractDetail(Long shopId, Long contractId) {
        Contract contract = contractRepository.findById(shopId, contractId);
        ContractDetailVo ret = new ContractDetailVo();
        ret.setId(contract.getId());
        ret.setInvalid(contract.getInvalid());
        ret.setAccount(contract.getAccount());
        ret.setPriority(contract.getPriority());
        ret.setQuota(contract.getQuota());
        ret.setCreator(contract.getCreator());
        ret.setModifier(contract.getModifier());

        if (contract.getBeginTime() != null) {
            ret.setBeginTime(contract.getBeginTime().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        if (contract.getEndTime() != null) {
            ret.setEndTime(contract.getEndTime().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        if (contract.getGmtCreate() != null) {
            ret.setGmtCreate(contract.getGmtCreate().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }
        if (contract.getGmtModified() != null) {
            ret.setGmtModified(contract.getGmtModified().atZone(ZoneId.systemDefault()).toLocalDateTime());
        }

        if (contract.getLogistics() != null) {
            ret.setLogistics(IdNameTypeVo.builder()
                    .id(contract.getLogisticsId())
                    .name(contract.getLogistics().getName())
                    .build());
        }

        List<IdNameTypeVo> regions = contractRegionRepository.findRegionIdsByContractId(contractId).stream()
                .map(regionRepository::findById)
                .map(region -> IdNameTypeVo.builder().id(region.getId()).name(region.getName()).build())
                .toList();
        ret.setRegions(regions);
        return ret;
    }

}
