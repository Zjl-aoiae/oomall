//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.service.dao;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.oomall.service.dao.bo.ServiceOrder;
import cn.edu.xmu.oomall.service.mapper.ServiceOrderPoMapper;
import cn.edu.xmu.oomall.service.mapper.po.ServiceOrderPo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 服务单数据访问对象
 */
@Repository
@Slf4j
public class ServiceOrderDao {

    @Value("${oomall.service.timeout}")
    private long timeout;

    private final ServiceOrderPoMapper serviceOrderPoMapper;
    private final SnowFlakeIdWorker snowFlakeIdWorker;

    @Autowired
    @Lazy
    public ServiceOrderDao(ServiceOrderPoMapper serviceOrderPoMapper, SnowFlakeIdWorker snowFlakeIdWorker) {
        this.serviceOrderPoMapper = serviceOrderPoMapper;
        this.snowFlakeIdWorker = snowFlakeIdWorker;
    }

    /**
     * 构建BO对象
     */
    private ServiceOrder build(ServiceOrderPo po) {
        ServiceOrder ret = CloneFactory.copy(new ServiceOrder(), po);
        if (ret != null) {
            ret.setServiceOrderDao(this);
        }
        return ret;
    }

    /**
     * 根据ID查找服务单
     */
    public ServiceOrder findById(Long id) {
        if (Objects.isNull(id)) {
            throw new IllegalArgumentException("findById: id is null");
        }
        log.debug("findById: id = {}", id);
        Optional<ServiceOrderPo> ret = this.serviceOrderPoMapper.findById(id);
        if (ret.isPresent()) {
            return this.build(ret.get());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "服务单", id));
        }
    }

    /**
     * 根据ID和店铺ID查找服务单
     */
    public ServiceOrder findByIdAndShopId(Long id, Long shopId) {
        if (Objects.isNull(id) || Objects.isNull(shopId)) {
            throw new IllegalArgumentException("findByIdAndShopId: id or shopId is null");
        }
        log.debug("findByIdAndShopId: id = {}, shopId = {}", id, shopId);
        Optional<ServiceOrderPo> ret = this.serviceOrderPoMapper.findByIdAndShopId(id, shopId);
        if (ret.isPresent()) {
            return this.build(ret.get());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "服务单", id));
        }
    }

    /**
     * 根据ID和服务商ID查找服务单
     */
    public ServiceOrder findByIdAndMaintainerId(Long id, Long maintainerId) {
        if (Objects.isNull(id) || Objects.isNull(maintainerId)) {
            throw new IllegalArgumentException("findByIdAndMaintainerId: id or maintainerId is null");
        }
        log.debug("findByIdAndMaintainerId: id = {}, maintainerId = {}", id, maintainerId);
        Optional<ServiceOrderPo> ret = this.serviceOrderPoMapper.findByIdAndMaintainerId(id, maintainerId);
        if (ret.isPresent()) {
            return this.build(ret.get());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "服务单", id));
        }
    }

    /**
     * 商户查询服务单列表
     */
    public List<ServiceOrder> retrieveByShopId(Long shopId, Byte status, Integer page, Integer pageSize) {
        log.debug("retrieveByShopId: shopId = {}, status = {}, page = {}, pageSize = {}",
                shopId, status, page, pageSize);
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        List<ServiceOrderPo> pos;
        if (Objects.nonNull(status)) {
            pos = this.serviceOrderPoMapper.findByShopIdAndStatus(shopId, status, pageable).getContent();
        } else {
            pos = this.serviceOrderPoMapper.findByShopId(shopId, pageable).getContent();
        }
        return pos.stream().map(this::build).collect(Collectors.toList());
    }

    /**
     * 服务商查询服务单列表
     */
    public List<ServiceOrder> retrieveByMaintainerId(Long maintainerId, Byte status, Integer page, Integer pageSize) {
        log.debug("retrieveByMaintainerId: maintainerId = {}, status = {}, page = {}, pageSize = {}",
                maintainerId, status, page, pageSize);
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        List<ServiceOrderPo> pos;
        if (Objects.nonNull(status)) {
            pos = this.serviceOrderPoMapper.findByMaintainerIdAndStatus(maintainerId, status, pageable).getContent();
        } else {
            pos = this.serviceOrderPoMapper.findByMaintainerId(maintainerId, pageable).getContent();
        }
        return pos.stream().map(this::build).collect(Collectors.toList());
    }

    /**
     * 插入服务单
     */
    public ServiceOrder insert(ServiceOrder serviceOrder, UserToken userToken) {
        serviceOrder.setCreatorId(userToken.getId());
        serviceOrder.setCreatorName(userToken.getName());
        serviceOrder.setGmtCreate(LocalDateTime.now());
        serviceOrder.setStatus(ServiceOrder.STATUS_PENDING);
        serviceOrder.setId(snowFlakeIdWorker.nextId());
        ServiceOrderPo po = CloneFactory.copy(new ServiceOrderPo(), serviceOrder);
        log.debug("insert: po = {}", po);
        this.serviceOrderPoMapper.save(po);
        return serviceOrder;
    }

    /**
     * 保存服务单
     */
    public void save(ServiceOrder serviceOrder, UserToken userToken) {
        if (Objects.isNull(serviceOrder.getId())) {
            throw new IllegalArgumentException("save: serviceOrder id is null");
        }
        serviceOrder.setModifierId(userToken.getId());
        serviceOrder.setModifierName(userToken.getName());
        serviceOrder.setGmtModified(LocalDateTime.now());
        ServiceOrderPo po = CloneFactory.copy(new ServiceOrderPo(), serviceOrder);
        log.debug("save: po = {}", po);
        this.serviceOrderPoMapper.save(po);
    }
}

