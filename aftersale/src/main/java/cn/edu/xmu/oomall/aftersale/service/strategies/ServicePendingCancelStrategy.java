package cn.edu.xmu.oomall.aftersale.service.strategies;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.AftersaleType;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
import cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus;
import cn.edu.xmu.oomall.aftersale.feign.RemoteServiceCancelClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 新增：待服务(3)状态的取消策略，支持顾客或服务商取消。
 */
@Component
@Slf4j
public class ServicePendingCancelStrategy implements AftersaleCancelStrategy {
    private static final int STATUS_SERVICE_PENDING = 3;

    private final RemoteServiceCancelClient serviceCancelClient;

    public ServicePendingCancelStrategy(RemoteServiceCancelClient serviceCancelClient) {
        this.serviceCancelClient = serviceCancelClient;
    }

    @Override
    public boolean supports(Integer status) {
        return STATUS_SERVICE_PENDING == status;
    }

    @Override
    public void execute(AftersaleOrder aftersaleOrder, String reason, CancelOperator operator) {
        if (!AftersaleType.isRepair(aftersaleOrder.getType())) {
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        log.info("{} 在待服务阶段取消售后单{}，原因:{}", operator, aftersaleOrder.getId(), reason);

        if (aftersaleOrder.getServiceOrderId() != null) {
            log.info("撤回服务单 serviceOrderId={}，aftersaleId={}", aftersaleOrder.getServiceOrderId(), aftersaleOrder.getId());
            var ret = serviceCancelClient.cancelService(aftersaleOrder.getShopId(), aftersaleOrder.getServiceOrderId());
            if (ret == null || ret.getErrno() != cn.edu.xmu.javaee.core.model.ReturnNo.OK) {
                log.error("撤回服务单失败: errno={} msg={}", ret == null ? "null" : ret.getErrno(), ret == null ? "null" : ret.getErrmsg());
                throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR);
            }
            aftersaleOrder.setServiceOrderId(null);
        } else {
            log.info("待服务阶段未创建服务单，直接取消售后单{}", aftersaleOrder.getId());
        }

        if (operator == CancelOperator.SHOP) {
            aftersaleOrder.setReasonShop(reason);
            log.info("商户发起取消，记录商户侧原因，通知顾客售后已取消，aftersaleId={}", aftersaleOrder.getId());
        } else {
            aftersaleOrder.setReasonCustomer(reason);
            log.info("顾客发起取消，通知商户售后已取消，shopId={}，aftersaleId={}", aftersaleOrder.getShopId(), aftersaleOrder.getId());
        }

        aftersaleOrder.setStatus(AftersaleStatus.CANCELED);
        aftersaleOrder.setConfirmTime(LocalDateTime.now());
    }
}
