package cn.edu.xmu.oomall.aftersale.controller;

import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.CancelAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveDto;
import cn.edu.xmu.oomall.aftersale.service.CancelOperator;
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

    @PutMapping("/{id}/confirm")
    public ResponseEntity<Void> confirmAftersale(
            @PathVariable("shopId") Long shopId,
            @PathVariable("id") Long afterSaleOrderId,
            @RequestBody ConfirmDto dto) {
        log.info("Confirm request: shopId={}, aftersaleId={}, confirm={}", shopId, afterSaleOrderId, dto);
        aftersaleService.confirmAftersale(shopId, afterSaleOrderId, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "验收退货商品", description = "PUT /shops/{shopId}/aftersales/{id}/receive，商家验收顾客退回的商品，记录检查结论。")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "验收完成"),
            @ApiResponse(responseCode = "400", description = "非法状态或参数", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class))),
            @ApiResponse(responseCode = "404", description = "售后单不存在", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class))),
            @ApiResponse(responseCode = "403", description = "售后单不属于该商户", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class)))
    })
    @PutMapping("/{id}/receive")
    public ResponseEntity<Void> receiveReturnedGoods(
            @PathVariable("shopId") Long shopId,
            @PathVariable("id") Long afterSaleOrderId,
            @RequestBody ReceiveDto dto) {
        log.info("Receive request: shopId={}, aftersaleId={}, payload={}", shopId, afterSaleOrderId, dto);
        aftersaleService.receiveReturnedGoods(shopId, afterSaleOrderId, dto);
        return ResponseEntity.ok().build();
    }

        // 取消售后：顾客或商家根据状态撤销售后单并写入取消原因
    @Operation(summary = "取消售后", description = "PUT /shops/{shopId}/aftersales/{id}/cancel，顾客可在待审核/待退货/待服务阶段取消，商户可在待服务阶段取消。可选请求头 X-Operator: CUSTOMER|SHOP，默认 CUSTOMER。")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "取消成功"),
            @ApiResponse(responseCode = "400", description = "非法状态或参数", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class))),
            @ApiResponse(responseCode = "404", description = "售后单不存在", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class))),
            @ApiResponse(responseCode = "403", description = "售后单不属于该商户", content = @Content(schema = @Schema(implementation = cn.edu.xmu.javaee.core.model.ReturnNo.class)))
    })
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelAftersale(
            @PathVariable("shopId") Long shopId,
            @PathVariable("id") Long afterSaleOrderId,
            @RequestBody CancelAftersaleDto cancelRequest,
            @RequestHeader(value = "X-Operator", required = false) String operatorHeader) {

        log.info("Cancel request: shopId={}, aftersaleId={}, payload={}", shopId, afterSaleOrderId, cancelRequest);
        CancelOperator operator = CancelOperator.fromHeader(operatorHeader);

        // 取消售后入口，委托策略处理
        aftersaleService.cancelAftersale(shopId, afterSaleOrderId, cancelRequest.getReason(), operator);
        return ResponseEntity.ok().build();
    }
}