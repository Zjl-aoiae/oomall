package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategyFactory;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

import static cn.edu.xmu.oomall.aftersale.service.state.AftersaleStatus.*;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class AftersaleService {

    private final AftersaleDao aftersaleDao;
    private final AftersaleConfirmStrategyFactory strategyFactory;
    // 新增：取消策略工厂
    private final AftersaleCancelStrategyFactory cancelStrategyFactory;

    public void confirmAftersale(Long shopId, Long afterSaleOrderId, ConfirmDto dto) {
        log.debug("确认售后单: afterSaleOrderId={}, confirm={}", afterSaleOrderId, dto);

        AftersaleOrder aftersaleOrder = validateAndGetAftersaleOrder(shopId, afterSaleOrderId, List.of(0));

        // 2. 使用策略模式
        AftersaleConfirmStrategy strategy = strategyFactory.getStrategy(dto.getConfirm());
        strategy.execute(aftersaleOrder, dto);

        // 3. 保存更新后的售后单
        aftersaleDao.save(aftersaleOrder);
        aftersaleOrder.setReasonShop(dto.getConclusion());
        log.debug("售后单已保存: afterSaleOrderId={}", afterSaleOrderId);
    }

    /**
     * 新增：取消售后单。
     */
    public void cancelAftersale(Long shopId, Long afterSaleOrderId, String reason) {
        log.debug("取消售后单: afterSaleOrderId={}, reason={}", afterSaleOrderId, reason);

        if (reason == null || reason.isBlank()) {
            log.error("取消原因为空: afterSaleOrderId={}", afterSaleOrderId);
            throw new BusinessException(ReturnNo.FIELD_NOTVALID);
        }

        // 新增：允许 0待审核、2待退货、3待服务 三个状态取消
        AftersaleOrder aftersaleOrder = validateAndGetAftersaleOrder(shopId, afterSaleOrderId, List.of(0, 2, 3));

        AftersaleCancelStrategy strategy = cancelStrategyFactory.getStrategy(aftersaleOrder.getStatus());
        strategy.execute(aftersaleOrder, reason);

        aftersaleDao.save(aftersaleOrder);
        log.debug("售后单已取消并保存: afterSaleOrderId={}", afterSaleOrderId);
    }

    private AftersaleOrder validateAndGetAftersaleOrder(Long shopId, Long afterSaleOrderId, List<Integer> allowedStatuses) {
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

        if (allowedStatuses.stream().noneMatch(status -> Objects.equals(status, aftersaleOrder.getStatus()))) {
            log.error("售后单状态错误: currentStatus={}, allowedStatuses={}", aftersaleOrder.getStatus(), allowedStatuses);
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        return aftersaleOrder;
    }
}