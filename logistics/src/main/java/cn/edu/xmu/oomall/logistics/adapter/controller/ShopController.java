package cn.edu.xmu.oomall.logistics.adapter.controller;

import cn.edu.xmu.javaee.core.aop.Audit;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.oomall.logistics.adapter.controller.dto.ContractDto;
import cn.edu.xmu.oomall.logistics.application.vo.ContractDetailVo;
import cn.edu.xmu.oomall.logistics.application.vo.ContractVo;
import cn.edu.xmu.oomall.logistics.domain.bo.Contract;
import cn.edu.xmu.oomall.logistics.application.ContractService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 *
 */
@RestController
@RequestMapping(value = "/shops/{shopId}", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Slf4j
public class ShopController {

    private final ContractService contractService;


    /**
     * 获得仓库物流
     * @param shopId
     * @param page  (not required)
     * @param pageSize (not required)
     * @return
     */
    @GetMapping("warehouses/{id}/contracts")
    @Audit(departName = "shops")
    public ReturnObject getLogisticsContracts(@PathVariable Long shopId,
                                              @PathVariable Long id,
                                              @RequestParam(required = false, defaultValue = "1") Integer page,
                                              @RequestParam(required = false, defaultValue = "10") Integer pageSize,
                                              @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        List<Contract> contracts = this.contractService.getContractsByWareHouseId(shopId,id,page,pageSize);
        List<ContractVo> contractVos = contracts.stream()
                .map(bo -> CloneFactory.copy(new ContractVo(),bo))
                .collect(java.util.stream.Collectors.toList());
        return new ReturnObject(new PageDto<>(contractVos, page, pageSize));
    }

    /**
     * 获得月结合同详情
     * @author shitijian
     */
    @GetMapping("/contracts/{id}")
    @Audit(departName = "shops")
    public ReturnObject getContractDetail(@PathVariable Long shopId,
                                          @PathVariable Long id,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        ContractDetailVo detail = this.contractService.getContractDetail(shopId, id);
        return new ReturnObject(detail);
    }

    /**
     * 商家新建仓库物流日结合同
     *
     */
    @PostMapping("/warehouses/{id}/logistics/{lid}/contracts")
    @Audit(departName = "shops")
    public ReturnObject addLogisticsContract(@PathVariable Long shopId,
                                             @PathVariable Long id,
                                             @PathVariable Long lid,
                                             @RequestBody @Validated({NewGroup.class}) ContractDto contractDto,
                                             @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        Contract contract = CloneFactory.copy(new Contract(), contractDto);
        contract.setShopId(shopId);
        contract.setLogisticsId(lid);
        contract = this.contractService.addContract(contract, user);
        return new ReturnObject(ReturnNo.CREATED,CloneFactory.copy(new ContractVo(),contract));
    }


    /**
     * 商家修改仓库物流合同
     *
     */
    @PutMapping("/contracts/{id}")
    @Audit(departName = "shops")
    public ReturnObject changeLogisticsContract(@PathVariable Long shopId,
                                                @PathVariable Long id,
                                                @RequestBody @Validated({UpdateGroup.class}) ContractDto contractDto,
                                                @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        Contract contract = CloneFactory.copy(new Contract(), contractDto);
        this.contractService.modifyContract(shopId,id,user,contract);
        return new ReturnObject();
    }

    /**
     * 商铺删除仓库物流合同
     *
     */
    @DeleteMapping ("/contracts/{id}")
    @Audit(departName = "shops")
    public ReturnObject delLogistics(@PathVariable Long shopId,
                                     @PathVariable Long id,
                                     @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        this.contractService.deleteContract(shopId,id,user);
        return new ReturnObject();
    }

    /**
     * 商铺启用物流合作
     *
     */
    @PutMapping("/contracts/{id}/resume")
    @Audit(departName = "shops")
    public ReturnObject resumeShopLogistics(@PathVariable Long shopId,
                                            @PathVariable Long id,
                                            @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        contractService.resumeAndSuspendContract(shopId,id,user,Contract.VALID);
        return new ReturnObject();
    }

    /**
     * 商铺停用物流合作
     *
     */
    @PutMapping("/contracts/{id}/suspend")
    @Audit(departName = "shops")
    public ReturnObject suspendShopLogistics(@PathVariable Long shopId,
                                             @PathVariable Long id,
                                             @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user){
        contractService.resumeAndSuspendContract(shopId,id,user,Contract.INVALID);
        return new ReturnObject();
    }

    /**
     * 商户新增合同配送地区
     * @author shitijian
     */
    @PostMapping("/contracts/{wid}/regions/{id}")
    @Audit(departName = "shops")
    public ReturnObject addContractRegion(@PathVariable Long shopId,
                                          @PathVariable Long wid,
                                          @PathVariable Long id,
                                          @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        contractService.addContractRegion(shopId, wid, id, user);
        return new ReturnObject();
    }

    /**
     * 商户或管理员取消合同中某个地区的配送
     * @author shitijian
     */
    @DeleteMapping("/contracts/{wid}/regions/{id}")
    @Audit(departName = "shops")
    public ReturnObject deleteContractRegion(@PathVariable Long shopId,
                                             @PathVariable Long wid,
                                             @PathVariable Long id,
                                             @cn.edu.xmu.javaee.core.aop.LoginUser UserToken user) {
        // 平台管理员可跨店铺操作，其余用户按shopId进行资源域控制
        Long scopeShopId = Objects.equals(PLATFORM, shopId) ? PLATFORM : shopId;
        contractService.deleteContractRegion(scopeShopId, wid, id, user);
        return new ReturnObject();
    }
}
