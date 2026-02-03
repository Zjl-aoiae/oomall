package cn.edu.xmu.oomall.logistics.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.logistics.dao.ExpressDao;
import cn.edu.xmu.oomall.logistics.dao.ContractDao;
import cn.edu.xmu.oomall.logistics.dao.bo.Express;
import cn.edu.xmu.oomall.logistics.model.LogisticsReturnNo;
import cn.edu.xmu.oomall.logistics.dao.bo.Contract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 2023-dgn3-009
 *
 * @author huangzian
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@Slf4j
@RequiredArgsConstructor
public class ExpressService {
    private final ContractDao contractDao;
    private final ExpressDao expressDao;

    public Express createExpress(Long shopId, Express express) {
        // contractId == 0，根据优先级选择合适的物流合同
        // if (express.getContractId() == 0) {
        //
        // }
        UserToken user = UserContext.getLoginUser();
        try {
            Contract contract = this.contractDao.findById(shopId, express.getContractId());
            log.debug("shopLogistics: shopLogistics = {}", contract);
            return contract.createExpress(shopId, express, user);
        } catch (BusinessException e) {
            log.error("createExpress failed: errno={}, message={}", e.getErrno(), e.getMessage(), e);
            String[] args = new String[] { "${Logistics.Create_Waybill_Failed}" };
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, JacksonUtil.toJson(args));
        }
    }

    public Express findExpressById(Long shopId, Long id) {
        Express express = this.expressDao.findById(shopId, id);

        if (Objects.nonNull(express)) {
            // 验证运单是否属于该商铺
            if (!Objects.equals(express.getShopId(), shopId)) {
                String[] args = new String[] { shopId.toString() };
                throw new BusinessException(LogisticsReturnNo.Express_Not_Belong_To_Shop,
                        JacksonUtil.toJson(args));
            }

            Byte status = express.getStatus();
            if (Objects.equals(status, Express.UNSHIPPED) || Objects.equals(status, Express.SHIPPED)
                    || Objects.equals(status, Express.REJECTED)) {
                express.getNewStatus();
            }
        }
        return express;
    }

    public Express retrieveExpressByBillCode(Long shopId, String billCode) {
        Express express = this.expressDao.retrieveByBillCode(shopId, billCode);

        if (Objects.nonNull(express)) {
            Byte status = express.getStatus();

            if (Objects.equals(status, Express.UNSHIPPED) || Objects.equals(status, Express.SHIPPED)
                    || Objects.equals(status, Express.REJECTED)) {
                express.getNewStatus();
            }
        }
        return express;
    }

    public void sendExpress(Long shopId, Long id, LocalDateTime startTime, LocalDateTime endTime) {
        UserToken user = UserContext.getLoginUser();
        Express express = this.expressDao.findById(shopId, id);

        express.getNewStatus();

        // 当前状态不允许揽收
        if (!express.allowStatus(Express.SHIPPED)) {
            String[] args = new String[] { id.toString(), express.getStatusName() };
            throw new BusinessException(LogisticsReturnNo.Express_Status_Not_Allowed,
                    JacksonUtil.toJson(args));
        }

        express.send(user, startTime, endTime);
    }

    public void cancelExpress(Long shopId, Long id) {
        UserToken user = UserContext.getLoginUser();
        Express express = this.expressDao.findById(shopId, id);

        express.getNewStatus();

        // 当前状态不允许取消
        if (!express.allowStatus(Express.CANCELED)) {
            String[] args = new String[] { id.toString(), express.getStatusName() };
            throw new BusinessException(LogisticsReturnNo.Express_Status_Not_Allowed,
                    JacksonUtil.toJson(args));
        }

        express.cancel(user);
    }

    public void confirmExpress(Long shopId, Long id, Byte status, UserToken user) {
        Express express = this.expressDao.findById(shopId, id);
        express.confirm(status, user);
    }
}
