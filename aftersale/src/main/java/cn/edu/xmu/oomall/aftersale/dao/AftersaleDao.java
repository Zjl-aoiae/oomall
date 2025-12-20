package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.mapper.po.Aftersale; // 改为引用 JPA 实体
import cn.edu.xmu.oomall.aftersale.mapper.AftersaleRepository; // 改为引用 Repository
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Repository
@Slf4j
@RequiredArgsConstructor
public class AftersaleDao {

    // 改为注入 JPA Repository
    private final AftersaleRepository aftersaleRepository;

    /**
     * 根据售后单ID从数据库查找售后单
     */
    public AftersaleOrder findById(Long aftersaleOrderId) {
        if (Objects.isNull(aftersaleOrderId) || aftersaleOrderId <= 0) {
            return null;
        }

        try {
            // 使用 JPA Repository 查询
            Optional<Aftersale> optional = aftersaleRepository.findById(aftersaleOrderId);
            if (!optional.isPresent()) {
                return null;
            }

            // 实体转换为 BO
            Aftersale entity = optional.get();
            return convertToBo(entity);

        } catch (Exception e) {
            throw new RuntimeException("查询售后单失败", e);
        }
    }

    /**
     * 将售后单对象保存到数据库
     */
    public void save(AftersaleOrder aftersaleOrder) {
        System.out.println("saving");
        if (Objects.isNull(aftersaleOrder)) {
            throw new IllegalArgumentException("售后单对象不能为空");
        }

        try {
            // BO 转换为实体
            Aftersale entity = convertToEntity(aftersaleOrder);

            // 保存到数据库
            aftersaleRepository.save(entity);
            System.out.println("saved");

        } catch (Exception e) {
            log.error("e: ", e);
            throw new RuntimeException("保存售后单失败", e);
        }
    }


    /**
     * 实体 转换为 BO
     */
    private AftersaleOrder convertToBo(Aftersale entity) {
        if (entity == null) {
            return null;
        }

        return AftersaleOrder.builder()
                .id(entity.getId())
                .type(entity.getType())
                .quantity(entity.getQuantity())
                .address(entity.getAddress())
                .contact(entity.getContact())
                .mobile(entity.getMobile())
                .serialNo(entity.getSerialNo())
                .orderId(entity.getOrderId())
                .orderItemId(entity.getOrderItemId())
                .status(entity.getStatus())
                .applyRefundAmount(entity.getApplyRefundAmount())
                .time(entity.getTime())
                .result(entity.getResult())
                .reasonCustomer(entity.getReasonCustomer())
                .reasonShop(entity.getReasonShop())
                .shopId(entity.getShopId())
                .serviceOrderId(entity.getServiceOrderId())
                .expressId(entity.getExpressId())
                .confirmTime(entity.getConfirmTime())
                .confirmedBy(entity.getConfirmedBy())
                .build();
    }

    /**
     * BO 转换为 实体
     */
    private Aftersale convertToEntity(AftersaleOrder bo) {
        if (bo == null) {
            return null;
        }

        Aftersale entity = new Aftersale();
        entity.setId(bo.getId());
        entity.setType(bo.getType());
        entity.setQuantity(bo.getQuantity());
        entity.setAddress(bo.getAddress());
        entity.setContact(bo.getContact());
        entity.setMobile(bo.getMobile());
        entity.setSerialNo(bo.getSerialNo());
        entity.setOrderId(bo.getOrderId());
        entity.setOrderItemId(bo.getOrderItemId());
        entity.setStatus(bo.getStatus());
        entity.setApplyRefundAmount(bo.getApplyRefundAmount());
        entity.setTime(bo.getTime());
        entity.setResult(bo.getResult());
        entity.setReasonCustomer(bo.getReasonCustomer());
        entity.setReasonShop(bo.getReasonShop());
        entity.setShopId(bo.getShopId());
        entity.setServiceOrderId(bo.getServiceOrderId());
        entity.setExpressId(bo.getExpressId());
        entity.setConfirmTime(bo.getConfirmTime());
        entity.setConfirmedBy(bo.getConfirmedBy());

        return entity;
    }
}