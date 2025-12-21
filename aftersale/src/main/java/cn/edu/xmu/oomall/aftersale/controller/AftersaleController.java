package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.oomall.aftersale.controller.dto.Confirm;
import cn.edu.xmu.oomall.aftersale.service.AftersaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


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
        log.info("Confirm request: shopId={}, aftersaleId={}, confirm={}", shopId, afterSaleOrderId, confirm);
        aftersaleService.confirmAftersale(shopId, afterSaleOrderId, confirm);
        return ResponseEntity.ok().build();
    }

        // 取消售后：顾客或商家根据状态撤销售后单并写入取消原因
    @Operation(summary = "取消售后", description = "PUT /shops/{shopId}/aftersales/{id}/{reason}/cancel，根据状态图在待审核/待退款/待退货/待服务四种状态下可取消。")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "取消成功"),
            @ApiResponse(responseCode = "400", description = "非法状态或参数", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class))),
            @ApiResponse(responseCode = "404", description = "售后单不存在", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class))),
            @ApiResponse(responseCode = "403", description = "售后单不属于该商户", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class)))
    })
    @PutMapping("/{id}/{reason}/cancel")
    public ResponseEntity<Void> cancelAftersale(
            @Parameter(description = "店铺ID", required = true) @PathVariable("shopId") Long shopId,
            @Parameter(description = "售后单ID", required = true) @PathVariable("id") Long afterSaleOrderId,
            @Parameter(description = "取消原因", required = true) @PathVariable("reason") String reason) {
        log.info("Cancel request: shopId={}, aftersaleId={}, reason={}", shopId, afterSaleOrderId, reason);
        aftersaleService.cancelAftersale(shopId, afterSaleOrderId, reason);
        return ResponseEntity.ok().build();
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