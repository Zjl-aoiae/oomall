package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.AftersaleOrder;
import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.feign.RemoteServiceOrderFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class AftersaleService {

    private final AftersaleDao aftersaleDao;

    private final RemoteServiceOrderFeignClient remoteServiceOrderFeignClient;
    // private final ExecuteConfirm executeConfirm;

    public void confirmAftersale(Long shopId, Long afterSaleOrderId, Confirm confirm) {

        // 1. 查找售后单（带店铺权限验证）
        AftersaleOrder aftersaleOrder = aftersaleDao.findById(afterSaleOrderId);
        if (aftersaleOrder == null) {
            System.out.println("AFTERSALE_NULL_ID");
            throw new BusinessException(ReturnNo.AFTERSALE_NULL_ID);
        }

        if(!Objects.equals(aftersaleOrder.getShopId(), shopId)){
            System.out.println("AFTERSALE_WRONG_SHOP_ID");
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_SHOP_ID);
        }

        if (aftersaleOrder.getStatus() != 0) { // 不是未审核状态
            System.out.println("AFTERSALE_WRONG_STATUS");
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        Integer newStatus;
        Integer result;
        String reasonShop = null;

        switch (confirm){
            case Service -> {
                System.out.println("confirming");
                aftersaleOrder.setStatus(3);
                aftersaleOrder.setConfirmTime(LocalDateTime.now());
                System.out.println("setted");

                ReturnObject returnObject = remoteServiceOrderFeignClient.createServiceOrder(shopId, afterSaleOrderId);

                System.out.println("sent");
            }
            case RefundOnly -> throw new RuntimeException("RefundOnly");
            case RefundAndReturn -> throw new RuntimeException("RefundAndReturn");

            default -> throw new RuntimeException("WRONG_CONFIRM");
        }

        aftersaleDao.save(aftersaleOrder);
        System.out.println("saved");
    }
}