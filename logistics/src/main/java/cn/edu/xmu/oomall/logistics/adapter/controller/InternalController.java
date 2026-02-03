package cn.edu.xmu.oomall.logistics.adapter.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.oomall.logistics.adapter.controller.dto.ExpressDto;
import cn.edu.xmu.oomall.logistics.adapter.controller.dto.SendPackageDto;
import cn.edu.xmu.oomall.logistics.dao.bo.Warehouse;
import cn.edu.xmu.oomall.logistics.model.LogisticsReturnNo;
import cn.edu.xmu.oomall.logistics.service.ExpressService;
import cn.edu.xmu.oomall.logistics.service.WarehouseService;
import cn.edu.xmu.oomall.logistics.dao.bo.Express;
import cn.edu.xmu.oomall.logistics.adapter.controller.vo.SimpleExpressVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators.Log;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 2024-dsg-111
 */
@RestController
@RequestMapping(value = "/internal", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class InternalController {

    private final ExpressService expressService;
    private final WarehouseService warehouseService;

    /**
     * 2024-dsg-111
     * 创建运单
     */
    @PostMapping("/shops/{shopId}/packages")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject createPackage(@PathVariable Long shopId,
            @Validated @RequestBody ExpressDto expressDto) {

        // 1. 获取商铺默认仓库 (用于补全地址)
        // 假设取第一个仓库作为默认发货/收货点
        List<Warehouse> warehouses = warehouseService.getWarehouses(shopId, 1, 10);
        if (warehouses == null || warehouses.isEmpty()) {
            String[] args = new String[] { shopId.toString() };
            return new ReturnObject(LogisticsReturnNo.Shop_No_Available_Warehouse, JacksonUtil.toJson(args));
        }
        Warehouse defaultWarehouse = warehouses.get(0);

        // 2. 基础构建器
        Express.ExpressBuilder builder = Express.builder()
                .contractId(expressDto.getContractId())
                .payMethod(expressDto.getPayMethod());

        // 3. 处理物品信息 (默认取列表第一个作为主要的 GoodsType 和 Weight)
        if (expressDto.getCargoDetails() != null && !expressDto.getCargoDetails().isEmpty()) {
            ExpressDto.PackageItemDto item = expressDto.getCargoDetails().get(0);
            builder.goodsType(item.getName())
                    .weight(item.getWeight());
        }

        // 4. 根据 PayMethod 决定 Sender 和 Receiver
        // 如果是寄方付sender是商铺warehouse地址；如果是收方付receiver是商铺warehouse地址
        if (expressDto.getPayMethod() != null && expressDto.getPayMethod() == 1) {
            // 寄方付 (Sender Pays): 商铺发货 -> 用户
            builder.sendRegionId(defaultWarehouse.getRegionId())
                    .sendAddress(defaultWarehouse.getAddress())
                    .sendName(defaultWarehouse.getSenderName())
                    .sendMobile(defaultWarehouse.getSenderMobile())

                    .receivRegionId(expressDto.getAddress().getRegionId())
                    .receivAddress(expressDto.getAddress().getAddress())
                    .receivName(expressDto.getAddress().getName())
                    .receivMobile(expressDto.getAddress().getMobile());
        } else {
            // 收方付 (Receiver Pays): 用户发货/退货 -> 商铺
            builder.sendRegionId(expressDto.getAddress().getRegionId())
                    .sendAddress(expressDto.getAddress().getAddress())
                    .sendName(expressDto.getAddress().getName())
                    .sendMobile(expressDto.getAddress().getMobile())

                    .receivRegionId(defaultWarehouse.getRegionId())
                    .receivAddress(defaultWarehouse.getAddress())
                    .receivName(defaultWarehouse.getSenderName())
                    .receivMobile(defaultWarehouse.getSenderMobile());
        }

        Express newExpress = this.expressService.createExpress(shopId, builder.build());
        return new ReturnObject(ReturnNo.CREATED, CloneFactory.copy(new SimpleExpressVo(), newExpress));
    }

    /**
     * 2024-dsg-111
     * 商户取消运单
     */
    @PutMapping("/shops/{shopId}/packages/{id}/cancel")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject cancelPackage(@PathVariable Long shopId, @PathVariable Long id) {
        this.expressService.cancelExpress(shopId, id);
        return new ReturnObject();
    }

    /**
     * 2024-dsg-111
     * 商户发出揽件
     */
    @PutMapping("/shops/{shopId}/packages/{id}/send")
    @Audit(departName = "shops")
    @Transactional(propagation = Propagation.REQUIRED)
    public ReturnObject sendPackage(@PathVariable Long shopId, @PathVariable Long id,
            @RequestBody SendPackageDto vo) {
        this.expressService.sendExpress(shopId, id, vo.getStartTime(), vo.getEndTime());
        return new ReturnObject();
    }
}