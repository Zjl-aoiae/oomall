package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.AftersaleType;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
import cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus;
import cn.edu.xmu.oomall.aftersale.feign.RemotePackageClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 新增：待退货(2)状态的取消策略。
 */
@Component
@Slf4j
public class ReturnPendingCancelStrategy implements AftersaleCancelStrategy {
    private static final int STATUS_RETURN_PENDING = 2;

    private final RemotePackageClient packageClient;

    public ReturnPendingCancelStrategy(RemotePackageClient packageClient) {
        this.packageClient = packageClient;
    }

    @Override
    public boolean supports(Integer status) {
        return STATUS_RETURN_PENDING == status;
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, String reason, CancelOperator operator) {
        if (!AftersaleType.isReturnOrExchange(aftersaleOrder.getType())) {
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        log.info("{} 在待退货阶段取消售后单{}，原因:{}", operator, aftersaleOrder.getId(), reason);

        if (aftersaleOrder.getExpressId() != null) {
            log.info("撤回运单 expressId={}，售后单={}", aftersaleOrder.getExpressId(), aftersaleOrder.getId());
            var ret = packageClient.cancelPackage(aftersaleOrder.getShopId(), aftersaleOrder.getExpressId());
            if (ret == null || ret.getErrno() != cn.edu.xmu.javaee.core.model.ReturnNo.OK) {
                log.error("撤回运单失败: errno={} msg={}", ret == null ? "null" : ret.getErrno(), ret == null ? "null" : ret.getErrmsg());
                throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR);
            }
            aftersaleOrder.setExpressId(null);
        } else {
            log.info("待退货阶段未创建运单，直接取消售后单{}", aftersaleOrder.getId());
        }

        log.info("通知商户售后取消，shopId={}，aftersaleId={}", aftersaleOrder.getShopId(), aftersaleOrder.getId());

        aftersaleOrder.setStatus(AftersaleStatus.CANCELED);
        aftersaleOrder.setReasonCustomer(reason);
        aftersaleOrder.setConfirmTime(LocalDateTime.now());
    }
}
