package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.mapper.AftersaleMapper;
import cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;

@Repository
@Slf4j
@RequiredArgsConstructor
public class AftersaleDao {

    private final AftersaleMapper aftersaleMapper;

    /**
     * 根据售后单ID从数据库查找售后单
     */
    public AftersaleOrder findById(Long aftersaleOrderId) {

        if (Objects.isNull(aftersaleOrderId) || aftersaleOrderId <= 0) {
            return null;
        }

        try {
            // 从数据库查询
            AftersalePo po = aftersaleMapper.selectById(aftersaleOrderId);

            if (po == null) {
                return null;
            }

            // PO 转换为 BO
            AftersaleOrder bo = convertToBo(po);

            return bo;

        } catch (Exception e) {
            throw new RuntimeException("查询售后单失败", e);
        }
    }

    /**
     * 将售后单对象保存到数据库
     */
    public void save(AftersaleOrder aftersaleOrder) {

        if (Objects.isNull(aftersaleOrder)) {
            throw new IllegalArgumentException("售后单对象不能为空");
        }

        try {
            // BO 转换为 PO
            AftersalePo po = convertToPo(aftersaleOrder);

            setUpdateInfo(po);

            int rows = aftersaleMapper.update(po);
            if (rows == 0) {
                throw new RuntimeException("更新售后单失败，可能已被删除或不存在");
            }
        } catch (Exception e) {
            throw new RuntimeException("保存售后单失败", e);
        }
    }

    /**
     * 根据ID和店铺ID查找售后单（带权限验证）
     */
    public AftersaleOrder findByIdAndShopId(Long aftersaleOrderId, Long shopId) {

        if (Objects.isNull(aftersaleOrderId) || aftersaleOrderId <= 0 ||
            Objects.isNull(shopId) || shopId <= 0) {
            return null;
        }

        try {
            AftersalePo po = aftersaleMapper.selectByIdAndShopId(aftersaleOrderId, shopId);

            if (po == null) {
                return null;
            }

            return convertToBo(po);

        } catch (Exception e) {
            throw new RuntimeException("查询售后单失败", e);
        }
    }

    /**
     * 验证店铺是否有权限操作该售后单
     */
    public boolean validateShopPermission(Long aftersaleId, Long shopId) {
        AftersaleOrder order = findByIdAndShopId(aftersaleId, shopId);
        return order != null;
    }

    /**
     * 更新售后单状态
     */
    public void updateStatus(Long aftersaleId, Integer status, String reasonShop, Long confirmedBy) {

        AftersaleOrder order = findById(aftersaleId);
        if (order == null) {
            throw new RuntimeException("售后单不存在, id: " + aftersaleId);
        }

        order.setStatus(status);
        if (reasonShop != null) {
            order.setReasonShop(reasonShop);
        }
        if (confirmedBy != null) {
            order.setConfirmedBy(confirmedBy);
        }
        order.setConfirmTime(LocalDateTime.now());

        save(order);
    }

    /**
     * BO 转换为 PO
     */
    private AftersalePo convertToPo(AftersaleOrder bo) {
        if (bo == null) {
            return null;
        }

        AftersalePo po = new AftersalePo();
        po.setId(bo.getId());
        po.setType(bo.getType());
        po.setQuantity(bo.getQuantity());
        po.setAddress(bo.getAddress());
        po.setContact(bo.getContact());
        po.setMobile(bo.getMobile());
        po.setSerialNo(bo.getSerialNo());
        po.setOrderId(bo.getOrderId());
        po.setOrderItemId(bo.getOrderItemId());
        po.setStatus(bo.getStatus());
        po.setApplyRefundAmount(bo.getApplyRefundAmount());
        po.setTime(bo.getTime());
        po.setResult(bo.getResult());
        po.setReasonCustomer(bo.getReasonCustomer());
        po.setReasonShop(bo.getReasonShop());
        po.setShopId(bo.getShopId());
        po.setServiceOrderId(bo.getServiceOrderId());
        po.setExpressId(bo.getExpressId());
        po.setConfirmTime(bo.getConfirmTime());
        po.setConfirmedBy(bo.getConfirmedBy());
        po.setBeDeleted((byte) 0); // 默认未删除

        return po;
    }

    /**
     * PO 转换为 BO
     */
    private AftersaleOrder convertToBo(AftersalePo po) {
        if (po == null) {
            return null;
        }

        return AftersaleOrder.builder()
                .id(po.getId())
                .aftersaleSn(po.getAftersaleSn())
                .type(po.getType())
                .quantity(po.getQuantity())
                .address(po.getAddress())
                .contact(po.getContact())
                .mobile(po.getMobile())
                .serialNo(po.getSerialNo())
                .orderId(po.getOrderId())
                .orderItemId(po.getOrderItemId())
                .status(po.getStatus())
                .applyRefundAmount(po.getApplyRefundAmount())
                .time(po.getTime())
                .result(po.getResult())
                .reasonCustomer(po.getReasonCustomer())
                .reasonShop(po.getReasonShop())
                .shopId(po.getShopId())
                .serviceOrderId(po.getServiceOrderId())
                .expressId(po.getExpressId())
                .confirmTime(po.getConfirmTime())
                .creatorId(po.getCreatorId())
                .creatorName(po.getCreatorName())
                .modifierId(po.getModifierId())
                .modifierName(po.getModifierName())
                .gmtCreate(po.getGmtCreate())
                .gmtModified(po.getGmtModified())
                .build();
    }

    /**
     * 设置创建信息
     */
    private void setCreateInfo(AftersalePo po) {
        LocalDateTime now = LocalDateTime.now();

        if (po.getGmtCreate() == null) {
            po.setGmtCreate(now);
        }
        if (po.getGmtModified() == null) {
            po.setGmtModified(now);
        }
        if (po.getBeDeleted() == null) {
            po.setBeDeleted((byte) 0);
        }
    }

    /**
     * 设置更新信息
     */
    private void setUpdateInfo(AftersalePo po) {
        po.setGmtModified(LocalDateTime.now());
    }
}