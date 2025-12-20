//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.oomall.aftersale.dao;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.SnowFlakeIdWorker;
import cn.edu.xmu.oomall.aftersale.dao.bo.Aftersale;
import cn.edu.xmu.oomall.aftersale.mapper.AftersalePoMapper;
import cn.edu.xmu.oomall.aftersale.mapper.po.AftersalePo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 售后单数据访问对象
 */
@Repository
@Slf4j
public class AftersaleDao {

    public static final String KEY = "A%d";

    @Value("${oomall.aftersale.timeout}")
    private long timeout;

    private final AftersalePoMapper aftersalePoMapper;
    private final SnowFlakeIdWorker snowFlakeIdWorker;

    @Autowired
    @Lazy
    public AftersaleDao(AftersalePoMapper aftersalePoMapper, SnowFlakeIdWorker snowFlakeIdWorker) {
        this.aftersalePoMapper = aftersalePoMapper;
        this.snowFlakeIdWorker = snowFlakeIdWorker;
    }

    /**
     * 构建BO对象
     */
    private Aftersale build(AftersalePo po) {
        Aftersale ret = CloneFactory.copy(new Aftersale(), po);
        if (ret != null) {
            ret.setAftersaleDao(this);
        }
        return ret;
    }

    /**
     * 根据ID查找售后单
     */
    public Aftersale findById(Long id) {
        if (Objects.isNull(id)) {
            throw new IllegalArgumentException("findById: id is null");
        }
        log.debug("findById: id = {}", id);
        Optional<AftersalePo> ret = this.aftersalePoMapper.findById(id);
        if (ret.isPresent()) {
            return this.build(ret.get());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "售后单", id));
        }
    }

    /**
     * 根据ID和顾客ID查找售后单
     */
    public Aftersale findByIdAndCustomerId(Long id, Long customerId) {
        if (Objects.isNull(id) || Objects.isNull(customerId)) {
            throw new IllegalArgumentException("findByIdAndCustomerId: id or customerId is null");
        }
        log.debug("findByIdAndCustomerId: id = {}, customerId = {}", id, customerId);
        Optional<AftersalePo> ret = this.aftersalePoMapper.findByIdAndCustomerId(id, customerId);
        if (ret.isPresent()) {
            return this.build(ret.get());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "售后单", id));
        }
    }

    /**
     * 根据ID和店铺ID查找售后单
     */
    public Aftersale findByIdAndShopId(Long id, Long shopId) {
        if (Objects.isNull(id) || Objects.isNull(shopId)) {
            throw new IllegalArgumentException("findByIdAndShopId: id or shopId is null");
        }
        log.debug("findByIdAndShopId: id = {}, shopId = {}", id, shopId);
        Optional<AftersalePo> ret = this.aftersalePoMapper.findByIdAndShopId(id, shopId);
        if (ret.isPresent()) {
            return this.build(ret.get());
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                    String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "售后单", id));
        }
    }

    /**
     * 顾客查询售后单列表
     */
    public List<Aftersale> retrieveByCustomerId(Long customerId, Byte type, Byte status, Integer page, Integer pageSize) {
        log.debug("retrieveByCustomerId: customerId = {}, type = {}, status = {}, page = {}, pageSize = {}",
                customerId, type, status, page, pageSize);
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        List<AftersalePo> pos;
        if (Objects.nonNull(type) && Objects.nonNull(status)) {
            pos = this.aftersalePoMapper.findByCustomerIdAndTypeAndStatus(customerId, type, status, pageable).getContent();
        } else if (Objects.nonNull(type)) {
            pos = this.aftersalePoMapper.findByCustomerIdAndType(customerId, type, pageable).getContent();
        } else if (Objects.nonNull(status)) {
            pos = this.aftersalePoMapper.findByCustomerIdAndStatus(customerId, status, pageable).getContent();
        } else {
            pos = this.aftersalePoMapper.findByCustomerId(customerId, pageable).getContent();
        }
        return pos.stream().map(this::build).collect(Collectors.toList());
    }

    /**
     * 商户查询售后单列表
     */
    public List<Aftersale> retrieveByShopId(Long shopId, Byte type, Byte status, LocalDateTime beginTime,
                                              LocalDateTime endTime, Integer page, Integer pageSize) {
        log.debug("retrieveByShopId: shopId = {}, type = {}, status = {}, beginTime = {}, endTime = {}, page = {}, pageSize = {}",
                shopId, type, status, beginTime, endTime, page, pageSize);
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        List<AftersalePo> pos;
        if (Objects.nonNull(beginTime) && Objects.nonNull(endTime)) {
            if (Objects.nonNull(type) && Objects.nonNull(status)) {
                pos = this.aftersalePoMapper.findByShopIdAndTypeAndStatusAndGmtCreateBetween(shopId, type, status,
                        beginTime, endTime, pageable).getContent();
            } else if (Objects.nonNull(type)) {
                pos = this.aftersalePoMapper.findByShopIdAndTypeAndGmtCreateBetween(shopId, type, beginTime, endTime,
                        pageable).getContent();
            } else if (Objects.nonNull(status)) {
                pos = this.aftersalePoMapper.findByShopIdAndStatusAndGmtCreateBetween(shopId, status, beginTime,
                        endTime, pageable).getContent();
            } else {
                pos = this.aftersalePoMapper.findByShopIdAndGmtCreateBetween(shopId, beginTime, endTime, pageable)
                        .getContent();
            }
        } else {
            if (Objects.nonNull(type) && Objects.nonNull(status)) {
                pos = this.aftersalePoMapper.findByShopIdAndTypeAndStatus(shopId, type, status, pageable).getContent();
            } else if (Objects.nonNull(type)) {
                pos = this.aftersalePoMapper.findByShopIdAndType(shopId, type, pageable).getContent();
            } else if (Objects.nonNull(status)) {
                pos = this.aftersalePoMapper.findByShopIdAndStatus(shopId, status, pageable).getContent();
            } else {
                pos = this.aftersalePoMapper.findByShopId(shopId, pageable).getContent();
            }
        }
        return pos.stream().map(this::build).collect(Collectors.toList());
    }

    /**
     * 插入售后单
     */
    public Aftersale insert(Aftersale aftersale, UserToken userToken) {
        aftersale.setCreatorId(userToken.getId());
        aftersale.setCreatorName(userToken.getName());
        aftersale.setGmtCreate(LocalDateTime.now());
        aftersale.setStatus(Aftersale.STATUS_NEW);
        aftersale.setId(snowFlakeIdWorker.nextId());
        // 生成售后单号
        String aftersaleSn = generateAftersaleSn(aftersale.getId());
        aftersale.setAftersaleSn(aftersaleSn);
        AftersalePo po = CloneFactory.copy(new AftersalePo(), aftersale);
        log.debug("insert: po = {}", po);
        this.aftersalePoMapper.save(po);
        return aftersale;
    }

    /**
     * 保存售后单
     */
    public void save(Aftersale aftersale, UserToken userToken) {
        if (Objects.isNull(aftersale.getId())) {
            throw new IllegalArgumentException("save: aftersale id is null");
        }
        aftersale.setModifierId(userToken.getId());
        aftersale.setModifierName(userToken.getName());
        aftersale.setGmtModified(LocalDateTime.now());
        AftersalePo po = CloneFactory.copy(new AftersalePo(), aftersale);
        log.debug("save: po = {}", po);
        this.aftersalePoMapper.save(po);
    }

    /**
     * 根据订单明细ID查找售后单
     */
    public List<Aftersale> findByOrderItemId(Long orderItemId) {
        log.debug("findByOrderItemId: orderItemId = {}", orderItemId);
        List<AftersalePo> pos = this.aftersalePoMapper.findByOrderItemId(orderItemId);
        return pos.stream().map(this::build).collect(Collectors.toList());
    }

    /**
     * 生成售后单号
     */
    private String generateAftersaleSn(Long id) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String dateStr = LocalDateTime.now().format(formatter);
        return String.format("AS%s%08d", dateStr, id % 100000000);
    }
}

