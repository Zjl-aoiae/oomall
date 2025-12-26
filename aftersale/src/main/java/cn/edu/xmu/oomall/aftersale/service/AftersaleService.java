package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveDto;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.service.AftersaleType;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategy;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleCancelStrategyFactory;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategy;
import cn.edu.xmu.oomall.aftersale.service.strategies.AftersaleConfirmStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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

    public void cancelAftersale(Long shopId, Long afterSaleOrderId, String reason, CancelOperator operator) {
        log.debug("取消售后单: afterSaleOrderId={}, reason={}, operator={}", afterSaleOrderId, reason, operator);

        if (reason == null || reason.isBlank() || reason.length() > 200) {
            log.error("取消原因为空或超长: afterSaleOrderId={}, len={}", afterSaleOrderId, reason == null ? null : reason.length());
            throw new BusinessException(ReturnNo.FIELD_NOTVALID);
        }

        AftersaleOrder aftersaleOrder = validateAndGetAftersaleOrder(shopId, afterSaleOrderId, List.of(NEW, RETURN_PENDING, SERVICE_PENDING));

        if (operator == CancelOperator.SHOP && aftersaleOrder.getStatus() != SERVICE_PENDING) {
            log.error("商户只能取消待服务状态的售后单: currentStatus={}", aftersaleOrder.getStatus());
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        AftersaleCancelStrategy strategy = cancelStrategyFactory.getStrategy(aftersaleOrder.getStatus());
        strategy.execute(aftersaleOrder, reason, operator);

        aftersaleDao.save(aftersaleOrder);
        log.debug("售后单已取消并保存: afterSaleOrderId={}", afterSaleOrderId);
    }

    public void receiveReturnedGoods(Long shopId, Long afterSaleOrderId, ReceiveDto dto) {
        log.debug("验收退货: afterSaleOrderId={}, payload={}", afterSaleOrderId, dto);

        if (dto == null || dto.getQualified() == null || (dto.getConclusion() != null && dto.getConclusion().length() > 500)) {
            log.error("验收参数非法: dto={}", dto);
            throw new BusinessException(ReturnNo.FIELD_NOTVALID);
        }

        AftersaleOrder aftersaleOrder = validateAndGetAftersaleOrder(shopId, afterSaleOrderId, List.of(RETURN_PENDING));

        if (!AftersaleType.isReturnOrExchange(aftersaleOrder.getType())) {
            log.error("售后类型不支持验收流程: type={}", aftersaleOrder.getType());
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        aftersaleOrder.setConfirmTime(LocalDateTime.now());
        aftersaleOrder.setReasonShop(composeReceiveMemo(dto));
        aftersaleOrder.setResult(Boolean.TRUE.equals(dto.getQualified()) ? 0 : 1);

        if (Boolean.TRUE.equals(dto.getQualified())) {
            aftersaleOrder.setStatus(FINISHED);
            log.info("验收通过，模拟调用退款模块: aftersaleId={}, shopId={}", afterSaleOrderId, shopId);
        } else {
            aftersaleOrder.setStatus(REJECTED);
            log.info("验收不通过，拒绝退货: aftersaleId={}, shopId={}, reason={}", afterSaleOrderId, shopId, dto.getConclusion());
        }

        aftersaleDao.save(aftersaleOrder);
        log.debug("验收流程完成，售后单已保存: afterSaleOrderId={}", afterSaleOrderId);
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

    private String composeReceiveMemo(ReceiveDto dto) {
        StringBuilder builder = new StringBuilder();
        if (dto.getGoodsStatus() != null && !dto.getGoodsStatus().isBlank()) {
            builder.append("货物状态:").append(dto.getGoodsStatus().trim());
        }
        if (dto.getConclusion() != null && !dto.getConclusion().isBlank()) {
            if (builder.length() > 0) {
                builder.append(" | ");
            }
            builder.append("检查结论:").append(dto.getConclusion().trim());
        }
        return builder.length() == 0 ? null : builder.toString();
    }
}