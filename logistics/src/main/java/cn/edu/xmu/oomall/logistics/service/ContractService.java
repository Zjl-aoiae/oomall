package cn.edu.xmu.oomall.logistics.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.dao.ContractDao;
import cn.edu.xmu.oomall.logistics.dao.WarehouseDao;
import cn.edu.xmu.oomall.logistics.dao.bo.Contract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author fan ninghan
 *         2023-dng3-008
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class ContractService {
    private final ContractDao contractDao;
    private final WarehouseDao warehouseDao;

    /**
     * 新增商铺的物流合作
     *
     */
    public Contract addContract(Contract contract) {
        contract.setInvalid(Contract.VALID);
        Contract bo = contractDao.insert(contract);
        bo = contractDao.findById(bo.getShopId(), bo.getId());
        return bo;
    }

    /**
     * 暂停或者恢复商铺的物流合作
     *
     */
    public void resumeAndSuspendContract(Long shopId, Long id, Byte invalid) {
        Contract bo = contractDao.findById(shopId, id);
        if (bo.getInvalid().equals(invalid)) {
            return;
        }
        bo.setInvalid(invalid);
        contractDao.save(bo);
    }

    /**
     * 修改商铺的物流合作
     *
     */
    public void modifyContract(Long shopId, Long id, Contract contract) {
        Contract bo = contractDao.findById(shopId, id);
        warehouseDao.findById(shopId, bo.getWarehouseId());
        // contract中id等属性未设定，可能导致插入新数据且部分为空出现错误
        bo.setBeginTime(contract.getBeginTime());
        bo.setEndTime(contract.getEndTime());
        bo.setQuota(contract.getQuota());
        if (contract.getAccount() != null) {
            bo.setAccount(contract.getAccount());
        }
        if (contract.getSecret() != null) {
            bo.setSecret(contract.getSecret());
        }
        if (contract.getPriority() != null) {
            bo.setPriority(contract.getPriority());
        }
        contractDao.save(bo);
    }

    /**
     * 取消商铺的物流合作
     *
     */
    public void deleteContract(Long shopId, Long id) {
        // find原因：检查shopId与shopLogisticsId是否匹配
        contractDao.findById(shopId, id);
        contractDao.deleteContract(shopId, id);
    }

    /**
     * 2024-dsg-115
     * 获得仓库物流合同
     * 
     * @author liboyang
     *
     * @param shopId
     * @param warehouseId
     * @param page
     * @param pageSize
     * @return
     */
    public List<Contract> getContractsByWareHouseId(Long shopId, Long warehouseId, Integer page, Integer pageSize) {
        return contractDao.retrieveByWareHouseId(shopId, warehouseId, page, pageSize);
    }

}
