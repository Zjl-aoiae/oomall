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

import static java.rmi.server.LogStream.log;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class AftersaleService {

    private final AftersaleDao aftersaleDao;

    private final RemoteServiceOrderFeignClient remoteServiceOrderFeignClient;

    public void confirmAftersale(Long shopId, Long afterSaleOrderId, Confirm confirm) {

        // 1. 查找售后单（带店铺权限验证）
        AftersaleOrder aftersaleOrder = aftersaleDao.findById(afterSaleOrderId);
        if (aftersaleOrder == null) {
            throw new BusinessException(ReturnNo.AFTERSALE_NULL_ID);
        }

        if(!Objects.equals(aftersaleOrder.getShopId(), shopId)){
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_SHOP_ID);
        }

        if (aftersaleOrder.getStatus() != 0) { // 不是未审核状态
            throw new BusinessException(ReturnNo.AFTERSALE_WRONG_STATUS);
        }

        Integer newStatus;
        Integer result;
        String reasonShop = null;

        switch (confirm){
            case Service -> {
                aftersaleOrder.setStatus(3);
                aftersaleOrder.setConfirmTime(LocalDateTime.now());

                ReturnObject returnObject = remoteServiceOrderFeignClient.createServiceOrder(shopId, afterSaleOrderId);

                // 2. 解析响应（用已有 ReturnNo、ReturnObject 逻辑）
                if (returnObject.getCode() == ReturnNo.CREATED) {
                    log("售后模块调用服务模块成功创建服务单");
                } else {
                    // 异常处理（按业务需求调整）
                    throw new RuntimeException("远程创建服务单失败：" + returnObject.getCode());
                }
            }
            case RefundOnly -> throw new RuntimeException("RefundOnly");
            case RefundAndReturn -> throw new RuntimeException("RefundAndReturn");

            default -> throw new RuntimeException("WRONG_CONFIRM");
        }



        aftersaleDao.save(aftersaleOrder);
    }
}