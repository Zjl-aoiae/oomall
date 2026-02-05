package cn.edu.xmu.oomall.logistics.application;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.logistics.domain.ContractRepository;
import cn.edu.xmu.oomall.logistics.domain.bo.Contract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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

}
