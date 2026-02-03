package cn.edu.xmu.oomall.logistics.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.dao.bo.Express;
import cn.edu.xmu.oomall.logistics.dao.logistics.LogisticsAdaptorFactory;
// import cn.edu.xmu.oomall.freight.mapper.jpa.ExpressPoMapper;
import cn.edu.xmu.oomall.logistics.mapper.mongo.ExpressMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import static cn.edu.xmu.javaee.core.model.Constants.IDNOTEXIST;

/**
 * 2023-dgn3-009
 *
 * @author huangzian,fan ninghan
 */

/**
 * @author Wu Yiwei
 * @date 2024/12/9
 * @description express 改为 mongo 存储
 */
@Repository
@Slf4j
public class ExpressDao {
    // private final ExpressPoMapper expressPoMapper;
    private final ExpressMapper expressMapper;
    @Lazy
    private final ContractDao contractDao;
    private final LogisticsAdaptorFactory factory;

    @Autowired
    @Lazy
    public ExpressDao(ExpressMapper expressMapper, ContractDao contractDao, LogisticsAdaptorFactory factory) {
        this.expressMapper = expressMapper;
        this.contractDao = contractDao;
        this.factory = factory;
    }

    public Express insert(Express bo, UserToken user) {
        bo.setId(System.currentTimeMillis() + (long) (Math.random() * 1000));
        bo.setCreator(user);
        bo.setGmtCreate(LocalDateTime.now());

        log.debug("save: bo = {}", bo);

        bo = expressMapper.save(bo);
        return bo;
    }

    public Express findById(Long shopId, Long id) throws RuntimeException {
        assert id != null : "id cannot be null";

        log.debug("findById: id = {}", id);

        Optional<Express> ret = expressMapper.findById(id);
        if (ret.isPresent()) {
            Express bo = ret.get();
            log.debug("findById: retrieve from database express = {}", bo);

            if (!PLATFORM.equals(shopId) && !shopId.equals(bo.getShopId())) {
                String[] args = new String[] { "${Logistics.Express_Name}", id.toString(), shopId.toString() };
                throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
            }

            build(bo);
            return bo;
        } else {
            String[] args = new String[] { "${Logistics.Express_Name}", id.toString() };
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        }
    }

    private void build(Express bo) throws RuntimeException {
        bo.setExpressDao(this);
        bo.setContractDao(this.contractDao);
        bo.setLogisticsAdaptor(this.factory);
    }

    public void save(Express bo, UserToken user) {
        bo.setModifier(user);
        bo.setGmtModified(LocalDateTime.now());

        log.debug("save: bo = {}", bo);

        Express updateBo = expressMapper.save(bo);
        if (IDNOTEXIST.equals(updateBo.getId())) {
            String[] args = new String[] { "${Logistics.Express_Name}", bo.getId().toString() };
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(args));
        }
    }

    public Express retrieveByBillCode(Long shopId, String billCode) throws RuntimeException {
        Express bo = this.expressMapper.findByBillCode(billCode);
        if (bo != null) {
            log.debug("retrieveByBillCode: retrieve from database express = {}", bo);

            if (!PLATFORM.equals(shopId) && !shopId.equals(bo.getShopId())) {
                String[] args = new String[] { "${Logistics.Express_Name}", bo.getId().toString(), shopId.toString() };
                throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(args));
            }
            build(bo);
            return bo;
        } else {
            return null;
        }
    }
}
