//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.PageDto;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.aftersale.controller.dto.ConfirmAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.CreateAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ModifyAftersaleDto;
import cn.edu.xmu.oomall.aftersale.controller.dto.ReceiveAftersaleDto;
import cn.edu.xmu.javaee.core.model.InternalReturnObject;
import cn.edu.xmu.oomall.aftersale.dao.AftersaleDao;
import cn.edu.xmu.oomall.aftersale.dao.HistoryDao;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.dao.bo.History;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.OrderClient;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.ServiceClient;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.po.OrderItemPo;
import cn.edu.xmu.oomall.aftersale.infrastructure.openfeign.vo.SimpleServiceOrderVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 售后单服务
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class AftersaleService {

    private final AftersaleDao aftersaleDao;
    private final HistoryDao historyDao;
    private final OrderClient orderClient;
    private final ServiceClient serviceClient;

    /**
     * 获得售后单的所有状态
     */
    public List<cn.edu.xmu.oomall.aftersale.controller.vo.StateVo> getStates() {
        return Aftersale.STATUSNAMES.entrySet().stream()
                .map(entry -> {
                    cn.edu.xmu.oomall.aftersale.controller.vo.StateVo vo = new cn.edu.xmu.oomall.aftersale.controller.vo.StateVo();
                    vo.setCode(entry.getKey());
                    vo.setName(entry.getValue());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 顾客提交售后单
     */
    public Aftersale createAftersale(Long orderItemId, CreateAftersaleDto dto, UserToken user) {
        // 调用订单模块接口检查订单明细的有效数量
        InternalReturnObject<OrderItemPo> orderItemResult = orderClient.getOrderItemById(orderItemId);
        
        if (orderItemResult.getErrno() != ReturnNo.OK.getErrNo()) {
            throw new BusinessException(ReturnNo.getReturnNoByCode(orderItemResult.getErrno()),
                    orderItemResult.getErrmsg());
        }
        
        OrderItemPo orderItem = orderItemResult.getData();
        if (orderItem == null) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format("订单明细(id=%d)不存在", orderItemId));
        }
        
        // 检查申请的数量小于订单明细中有效商品的数量（未退货换货）
        Long validQuantity = orderItem.getValidQuantity() != null ? 
                orderItem.getValidQuantity() : Long.valueOf(orderItem.getQuantity());
        
        if (dto.getQuantity() > validQuantity) {
            throw new BusinessException(ReturnNo.APPLICATION_PARAM_ERR,
                    String.format("申请数量(%d)超过订单明细有效数量(%d)", dto.getQuantity(), validQuantity));
        }
        
        Aftersale aftersale = new Aftersale();
        aftersale.setType(dto.getType());
        aftersale.setQuantity(dto.getQuantity());
        aftersale.setReason(dto.getReason());
        aftersale.setOrderItemId(orderItemId);
        aftersale.setCustomerId(user.getId());
        // 从订单明细获取店铺ID
        if (orderItem.getShopId() != null) {
            aftersale.setShopId(orderItem.getShopId());
        } else {
            log.warn("订单明细(id={})没有店铺ID，售后单将无法设置店铺ID", orderItemId);
        }
        
        if (Objects.nonNull(dto.getConsignee())) {
            aftersale.setRegionId(dto.getConsignee().getRegionId());
            aftersale.setAddress(dto.getConsignee().getAddress());
            aftersale.setConsignee(dto.getConsignee().getName());
            aftersale.setMobile(dto.getConsignee().getMobile());
        }
        
        Aftersale ret = aftersaleDao.insert(aftersale, user);
        // 记录轨迹
        historyDao.insert(ret.getId(), "顾客提交售后单", user);
        return ret;
    }

    /**
     * 顾客查询所有的可申请售后的订单明细
     */
    public PageDto<Object> queryAllReturnOrder(Integer page, Integer pageSize, UserToken user) {
        // 调用订单模块接口查询可申请售后的订单明细
        // 已经申请过退货或者换货的订单明细不会返回
        InternalReturnObject<List<OrderItemPo>> result = orderClient.getReturnableOrderItems(
                user.getId(), page, pageSize);
        
        if (result.getErrno() != ReturnNo.OK.getErrNo()) {
            throw new BusinessException(ReturnNo.getReturnNoByCode(result.getErrno()),
                    result.getErrmsg());
        }
        
        List<Object> orderItemList = result.getData() != null ? 
                result.getData().stream()
                        .map(orderItem -> {
                            // 转换为VO或DTO返回
                            // TODO: 可以创建OrderItemVo类来封装返回数据
                            return orderItem;
                        })
                        .collect(Collectors.toList()) : List.of();
        
        return new PageDto<>(orderItemList, page, pageSize);
    }

    /**
     * 顾客查询所有的售后单列表
     */
    public PageDto<Aftersale> getAftersales(Integer page, Integer pageSize, Byte state, Byte type, UserToken user) {
        List<Aftersale> list = aftersaleDao.retrieveByCustomerId(user.getId(), type, state, page, pageSize);
        return new PageDto<>(list, page, pageSize);
    }

    /**
     * 顾客查询售后单详情
     */
    public Aftersale getAftersaleById(Long id, UserToken user) {
        return aftersaleDao.findByIdAndCustomerId(id, user.getId());
    }

    /**
     * 顾客修改售后单信息
     */
    public void modifyAftersale(Long id, ModifyAftersaleDto dto, UserToken user) {
        Aftersale aftersale = aftersaleDao.findByIdAndCustomerId(id, user.getId());
        if (!Objects.equals(aftersale.getStatus(), Aftersale.STATUS_NEW)) {
            throw new BusinessException(ReturnNo.STATENOTALLOW,
                    String.format("售后单(id=%d)只能在申请状态修改", id));
        }
        if (Objects.nonNull(dto.getReason())) {
            aftersale.setReason(dto.getReason());
        }
        if (Objects.nonNull(dto.getConsignee())) {
            aftersale.setRegionId(dto.getConsignee().getRegionId());
            aftersale.setAddress(dto.getConsignee().getAddress());
            aftersale.setConsignee(dto.getConsignee().getName());
            aftersale.setMobile(dto.getConsignee().getMobile());
        }
        aftersaleDao.save(aftersale, user);
        historyDao.insert(id, "顾客修改售后单信息", user);
    }

    /**
     * 顾客取消售后单
     */
    public void cancelAftersale(Long id, UserToken user) {
        Aftersale aftersale = aftersaleDao.findByIdAndCustomerId(id, user.getId());
        aftersale.cancel(user);
        aftersaleDao.save(aftersale, user);
        historyDao.insert(id, "顾客取消售后单", user);
    }

    /**
     * 商户查看所有售后单
     */
    public PageDto<Aftersale> getAllAftersales(Long shopId, Byte type, Byte state, String beginTimeStr,
                                                String endTimeStr, Integer page, Integer pageSize, UserToken user) {
        LocalDateTime beginTime = null;
        LocalDateTime endTime = null;
        if (Objects.nonNull(beginTimeStr) && Objects.nonNull(endTimeStr)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            try {
                beginTime = LocalDateTime.parse(beginTimeStr, formatter);
                endTime = LocalDateTime.parse(endTimeStr, formatter);
            } catch (Exception e) {
                log.warn("parse time error: {}", e.getMessage());
            }
        }
        List<Aftersale> list = aftersaleDao.retrieveByShopId(shopId, type, state, beginTime, endTime, page, pageSize);
        return new PageDto<>(list, page, pageSize);
    }

    /**
     * 商户查询售后单详情
     */
    public Aftersale getAftersaleByIdForShop(Long shopId, Long id, UserToken user) {
        return aftersaleDao.findByIdAndShopId(id, shopId);
    }

    /**
     * 商家取消售后单
     */
    public void cancelAftersaleByShop(Long shopId, Long id, UserToken user) {
        Aftersale aftersale = aftersaleDao.findByIdAndShopId(id, shopId);
        aftersale.cancel(user);
        aftersaleDao.save(aftersale, user);
        historyDao.insert(id, "商家取消售后单", user);
    }

    /**
     * 商户审核售后单
     */
    public void confirmAftersale(Long shopId, Long id, ConfirmAftersaleDto dto, UserToken user) {
        Aftersale aftersale = aftersaleDao.findByIdAndShopId(id, shopId);
        aftersale.confirm(dto.getConfirm(), dto.getConclusion(), dto.getType(), user);
        aftersaleDao.save(aftersale, user);
        String action = dto.getConfirm() ? "商户同意售后单" : "商户拒绝售后单";
        historyDao.insert(id, action, user);
    }

    /**
     * 商户验收买家的退（换）货
     */
    public void receiveAftersale(Long shopId, Long id, ReceiveAftersaleDto dto, UserToken user) {
        Aftersale aftersale = aftersaleDao.findByIdAndShopId(id, shopId);
        aftersale.receive(dto.getConfirm(), dto.getConclusion(), dto.getSerialNo(), user);
        aftersaleDao.save(aftersale, user);
        String action = dto.getConfirm() ? "商户验收通过" : "商户验收不通过";
        historyDao.insert(id, action, user);
    }

    /**
     * 通过售后单id查询售后轨迹
     */
    public PageDto<History> getAllHistory(Long id, Integer page, Integer pageSize, UserToken user) {
        List<History> list = historyDao.retrieveByAftersaleId(id, page, pageSize);
        return new PageDto<>(list, page, pageSize);
    }

    /**
     * 商户查询售后的服务单信息
     */
    public Object getAfterService(Long shopId, Long id, UserToken user) {
        Aftersale aftersale = aftersaleDao.findByIdAndShopId(id, shopId);
        Long serviceId = aftersale.getServiceId();
        
        if (serviceId == null) {
            return null;
        }
        
        // 调用服务模块接口查询服务单信息
        try {
            InternalReturnObject<SimpleServiceOrderVo> serviceResult = 
                serviceClient.getServiceOrderById(shopId, serviceId);
            
            if (serviceResult.getErrno() == ReturnNo.OK.getErrNo() && serviceResult.getData() != null) {
                return serviceResult.getData();
            } else {
                log.warn("查询服务单(id={})失败: {}，返回serviceId", serviceId, serviceResult.getErrmsg());
                // 调用失败时返回serviceId作为fallback，保持向后兼容
                return serviceId;
            }
        } catch (Exception e) {
            log.error("调用服务模块查询服务单异常，服务单id: {}，返回serviceId", serviceId, e);
            // 调用异常时返回serviceId作为fallback，保持向后兼容
            return serviceId;
        }
    }
}

