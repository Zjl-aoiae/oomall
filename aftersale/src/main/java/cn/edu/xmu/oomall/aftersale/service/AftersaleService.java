package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class AftersaleService {

    private final AftersaleDao aftersaleDao;
    private final AftersaleConfirmStrategyFactory strategyFactory;

    public void confirmAftersale(Long shopId, Long afterSaleOrderId, Confirm confirm) {
        log.debug("确认售后单: afterSaleOrderId={}, confirm={}", afterSaleOrderId, confirm);

        AftersaleOrder aftersaleOrder = validateAndGetAftersaleOrder(shopId, afterSaleOrderId);

        // 2. 使用策略模式
        AftersaleConfirmStrategy strategy = strategyFactory.getStrategy(confirm);
        strategy.execute(aftersaleOrder, shopId, afterSaleOrderId);

        // 3. 保存更新后的售后单
        aftersaleDao.save(aftersaleOrder);
        log.debug("售后单已保存: afterSaleOrderId={}", afterSaleOrderId);
    }

    private AftersaleOrder validateAndGetAftersaleOrder(Long shopId, Long afterSaleOrderId) {
        AftersaleOrder aftersaleOrder = aftersaleDao.findById(afterSaleOrderId);

        if (aftersaleOrder == null) {
            log.error("售后单不存在: id={}", afterSaleOrderId);
            throw new BusinessException(ReturnNo.AFTERSALE_NULL_ID);
        }

        if (!Objects.equals(aftersaleOrder.getShopId(), shopId)) {
            log.error("店铺ID不匹配: shopId={}, aftersaleShopId={}",
                shopId, aftersaleOrder.getShopId());
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_SHOP_ID);
        }

        if (aftersaleOrder.getStatus() != 0) {
            log.error("售后单状态错误: currentStatus={}", aftersaleOrder.getStatus());
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        return aftersaleOrder;
    }
}