package cn.edu.xmu.oomall.logistics.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.logistics.domain.bo.Contract;
import cn.edu.xmu.oomall.logistics.domain.logistics.LogisticsAdaptorFactory;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.ContractPoMapper;
import cn.edu.xmu.oomall.logistics.infrastructure.mapper.jpa.po.ContractPo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 */
@Repository
@Slf4j
public class ContractRepository {
    public static final String KEY = "SL%d";

    private final RedisUtil redisUtil;
    private final ExpressRepository expressRepository;
    private final LogisticsAdaptorFactory factory;
    private final LogisticsRepository logisticsRepository;
    private final ContractPoMapper contractPoMapper;

    @Value("${oomall.freight.shop-logistics.timeout}")
    private int timeout;

    @Autowired
    @Lazy
    public ContractRepository(RedisUtil redisUtil, ContractPoMapper contractPoMapper,
                              ExpressRepository expressRepository, LogisticsAdaptorFactory factory, LogisticsRepository logisticsRepository) {
        this.redisUtil = redisUtil;
        this.contractPoMapper = contractPoMapper;
        this.expressRepository = expressRepository;
        this.factory = factory;
        this.logisticsRepository = logisticsRepository;
    }

    private void build(Contract bo){
        bo.setExpressRepository(this.expressRepository);
        bo.setLogisticsRepository(this.logisticsRepository);
        bo.setLogisticsAdaptor(this.factory);
    }


    private Contract build(ContractPo po, Optional<String> redisKey) throws RuntimeException{
        Contract bo = CloneFactory.copy(new Contract(), po);
        this.build(bo);
        redisKey.ifPresent(key -> redisUtil.set(key, bo, timeout));
        return bo;
    }

    /**
     * 插入店铺物流
     *
     * @param contract
     *
     * @return
     */
    public Contract insert(Contract contract, UserToken user1) throws RuntimeException {

        UserToken user = UserContext.getLoginUser();
        contract.setInvalid(Contract.VALID);
        contract.setGmtCreate(Instant.now());
        contract.setCreator(user.getName());

        ContractPo savedPo = contractPoMapper.save(CloneFactory.copyNotNull(new ContractPo(), contract));
        contract.setId(savedPo.getId());
        return contract;
    }


    /**
     * 修改店铺物流
     *
     * @param bo
     *
     * @return
     */
    public void update(Contract bo, UserToken user1) throws RuntimeException {
        Assert.notNull(bo, "contract obj should not be null");
        ContractPo oldPo = this.findPo(bo.getId());
        UserToken user = UserContext.getLoginUser();
        bo.setModifier(user.getName());
        bo.setGmtModified(Instant.now());
        ContractPo po = CloneFactory.copyNotNull(oldPo, bo);
        contractPoMapper.save(po);

    }


    public Contract findById(Long shopId, Long id) throws RuntimeException{
        if (null == id) {
            throw new IllegalArgumentException("ShopLogistics.findById: shopLogistic id is null");
        }
        log.debug("findObjById: id = {}", id);
        String key = String.format(KEY, id);

        Contract contract = (Contract) redisUtil.get(key);
        if (contract != null) {
            this.build(contract);
            log.debug("redis shopLogistics = {}", contract);
            if(!PLATFORM.equals(shopId) && !shopId.equals(contract.getShopId())){
                throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, String.format(ReturnNo.RESOURCE_ID_OUTSCOPE.getMessage(), "商铺物流", id, shopId));
            }
            return contract;
        } else {
            Optional<ContractPo> po = this.contractPoMapper.findById(id);
            if (po.isPresent()) {
                if(!po.get().getShopId().equals(shopId))
                    throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, String.format(ReturnNo.RESOURCE_ID_OUTSCOPE.getMessage(), "商铺物流", id, shopId));
                return this.build(po.get(), Optional.of(key));
            }
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "商铺物流", id));
        }
    }

    /**
     * @author 37220222203558
     * 2024-dsg116
     */
    public List<Contract> findByWarehouseId(Long warehouseId) throws RuntimeException{
        List<ContractPo> poList = contractPoMapper.findAllByWarehouseId(warehouseId);
        List<Contract> boList = new ArrayList<>();
        for(ContractPo po : poList){
            boList.add(CloneFactory.copy(new Contract(), po));
        }
        return boList;
    }

    public void deleteContract(Long shopId, Long id) {
        this.findById(shopId,id);
        //deleteById方法的返回值为void
        this.contractPoMapper.deleteById(id);
    }

    /**
     * 2024-dsg-115
     * @author liboyang
     * 获得仓库物流的月结合同
     */
    public List<Contract> retrieveByWareHouseId(Long shopId,Long warehouseId,Integer page, Integer pageSize) {
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        return this.contractPoMapper.findAllByShopIdAndWarehouseIdOrderByPriorityAsc(shopId,warehouseId,pageable).stream()
                .map(po -> {
                    Contract bo = CloneFactory.copy(new Contract(), po);
                    this.build(bo);
                    return bo;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    private ContractPo findPo(Long id){
        return this.contractPoMapper.findById(id).orElseThrow(()->
        {
            String[] args = new String[]{};
            return new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        });
    }
}
