package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping(value="/shops/{shopId}/aftersales", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class AftersaleController {

    private final AftersaleService aftersaleService;

    @PutMapping("/{id}/{confirm}")
    public ResponseEntity<Void> confirmAftersale(
            @PathVariable("shopId") Long shopId,
            @PathVariable("id") Long afterSaleOrderId,
            @PathVariable("confirm") Confirm confirm) {

        try {
            aftersaleService.confirmAftersale(shopId, afterSaleOrderId, confirm);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}/{reason}/cancel")
    public ResponseEntity<Void> cancelAftersale(
            @PathVariable("shopId") Long shopId,
            @PathVariable("id") Long afterSaleOrderId,
            @PathVariable("reason") String reason) {

        try {
            // 新增：取消售后入口，委托状态模式处理
            aftersaleService.cancelAftersale(shopId, afterSaleOrderId, reason);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("取消售后失败: afterSaleOrderId={}, reason={}", afterSaleOrderId, reason, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}