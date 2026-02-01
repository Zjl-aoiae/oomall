//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application;

import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.oomall.freight.model.FreightReturnNo;
import cn.edu.xmu.oomall.freight.application.vo.FreightPriceVo;
import cn.edu.xmu.oomall.freight.application.vo.PieceTemplateVo;
import cn.edu.xmu.oomall.freight.application.vo.ProductItemVo;
import cn.edu.xmu.oomall.freight.application.vo.SimpleIdNameVo;
import cn.edu.xmu.oomall.freight.application.vo.WeightTemplateVo;
import cn.edu.xmu.oomall.freight.domain.TemplateRepository;
import cn.edu.xmu.oomall.freight.domain.bo.ProductItem;
import cn.edu.xmu.oomall.freight.domain.bo.Region;
import cn.edu.xmu.oomall.freight.domain.RegionRepository;
import cn.edu.xmu.oomall.freight.domain.bo.template.*;
import cn.edu.xmu.oomall.freight.domain.template.RegionTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Comparator;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

@Service
@Transactional(propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class RegionTemplateService {

    private final TemplateRepository templateRepository;
    private final RegionRepository regionRepository;
    private final RedisUtil redisUtil;
    private final RegionTemplateRepository regionTemplateRepository;
    private final TemplateReuseService templateReuseService;

    /**
     * 根据地区模板 id 修改重量或件数模板明细（由 Controller 调用，内部完成查现有关联并设置 templateId）
     *
     * @param shopId           店铺 id
     * @param regionTemplateId 地区模板 id（重量/件数明细 id）
     * @param bo               待更新的地区模板数据（id 已设为 regionTemplateId，其余字段来自请求体）
     * @param regionIds        地区 id 列表
     * @param clazz            Weight.class 或 Piece.class
     */
    @Transactional
    public void updateRegionTemplateById(Long shopId, Long regionTemplateId, RegionTemplate bo, List<Long> regionIds,
            Class<?> clazz) {
        RegionTemplate existing = findRegionTemplateById(regionTemplateId);
        bo.setId(regionTemplateId);
        bo.setTemplateId(existing.getTemplateId());
        updateRegionTemplate(shopId, bo, regionIds, clazz);
    }

    /**
     * 管理员修改重量或件数模板明细（内部方法，要求 bo 已设置 templateId）
     *
     * @param shopId
     * @param bo
     */
    @Transactional
    public void updateRegionTemplate(Long shopId, RegionTemplate bo, List<Long> regionIds, Class clazz) {
        Template template = this.templateReuseService.findTemplateById(shopId, bo.getTemplateId());
        if (!template.gotType().getClass().equals(clazz)) {
            throw new BusinessException(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH);
        }

        List<Long> ids = getValidRegionId(regionIds);

        for (Long regionId : ids) {
            Optional<RegionTemplate> existingRegionTemplate = this.regionTemplateRepository
                    .retrieveByTemplateAndRegionId(template, regionId);

            // 如果存在，且不是当前正在更新的记录，则抛出冲突异常
            if (existingRegionTemplate.isPresent() && !existingRegionTemplate.get().getId().equals(bo.getId())) {
                log.warn("updateRegionTemplate: 地区 {} 已经被模板 {} 的其他明细项（ID={}）占用",
                        regionId, template.getId(), existingRegionTemplate.get().getId());
                throw new BusinessException(FreightReturnNo.FREIGHT_REGIONEXIST,
                        String.format(FreightReturnNo.FREIGHT_REGIONEXIST.getMessage(), regionId));
            }
        }

        bo.setRegionIds(ids);
        String key = this.regionTemplateRepository.update(template, bo);
        this.redisUtil.del(key);
    }

    /**
     * 管理员定义重量或件数模板明细
     * 
     * @param shopId
     * @param regionTemplate
     */
    @Transactional
    public void insertRegionTemplate(Long shopId, RegionTemplate regionTemplate, List<Long> regionIds, Class clazz) {
        log.debug("insertRegionTemplate: regionTemplate={}", regionTemplate);
        List<Long> ids = getValidRegionId(regionIds);

        // 获取模板
        Template template = this.templateReuseService.findTemplateById(shopId, regionTemplate.getTemplateId());

        if (!template.gotType().getClass().equals(clazz)) {
            throw new BusinessException(FreightReturnNo.FREIGHT_TEMPLATENOTMATCH);
        }

        for (Long regionId : ids) {
            if (this.regionTemplateRepository.retrieveByTemplateAndRegionId(template, regionId).isPresent()) {
                log.warn("insertRegionTemplate: 地区 {} 已经在模板 {} 中定义", regionId, template.getId());
                throw new BusinessException(FreightReturnNo.FREIGHT_REGIONEXIST,
                        String.format(FreightReturnNo.FREIGHT_REGIONEXIST.getMessage(), regionId));
            }
        }

        regionTemplate.setRegionIds(ids);
        this.regionTemplateRepository.insert(template, regionTemplate);
    }

    /**
     * 管理员删除地区模板
     * 
     * @param shopId 商铺id
     * @param rid    地区模板id
     */
    public void deleteRegionTemplate(Long shopId, Long rid) {
        RegionTemplate regionTemplate = this.regionTemplateRepository.findById(rid)
                .orElseThrow(() -> new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                        String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "地区模板", rid)));
        log.debug("deleteRegionTemplate-regionTemplate:{}", regionTemplate);

        // 获取关联的模板和地区ID - findById 需要 shopId 和 templateId 两个参数
        Template template = templateRepository.findById(shopId, regionTemplate.getTemplateId())
                .orElseThrow(() -> new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                        String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "模板",
                                regionTemplate.getTemplateId())));
        List<Long> regionIds = regionTemplate.getRegionIds();

        // 对每个关联的地区调用 delete 方法
        if (regionIds != null && !regionIds.isEmpty()) {
            for (Long regionId : regionIds) {
                this.regionTemplateRepository.delete(template, regionId);
            }
        }
    }

    /**
     * 根据地区模板 id 查询地区模板（用于 update 时获取 templateId）
     * 
     * @param id 地区模板 id
     * @return 地区模板
     */
    public RegionTemplate findRegionTemplateById(Long id) {
        return this.regionTemplateRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                        String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "地区模板", id)));
    }

    /**
     * 店家或管理员查询运费模板下属所有地区模板明细
     * 
     * @param shopId     商铺id
     * @param templateId 模板id
     * @param page
     * @param pageSize
     */
    public List<RegionTemplate> retrieveRegionTemplateById(Long shopId, Long templateId, Integer page,
            Integer pageSize) {
        Template template = this.templateReuseService.findTemplateById(shopId, templateId);
        return this.regionTemplateRepository.retrieveByTemplate(template, page, pageSize);
    }

    /**
     * 克隆模板时，其关联的运费模板也需要克隆
     * 
     * @param id
     * @param shopId
     */
    public IdNameTypeVo cloneTemplate(Long id, Long shopId) {
        Template template = this.templateReuseService.findTemplateById(shopId, id);

        // 克隆template
        template.setId(null);
        template.setDefaultModel((byte) 0);
        Template template1 = this.templateRepository.insert(template, null);

        // 按template将所有关联的regionTemplate取出，将其id和objectId设为0重新插入数据库
        this.regionTemplateRepository.retrieveByTemplate(template).stream().forEach(regionTemplate -> {
            regionTemplate.setTemplateId(template1.getId());
            regionTemplate.setObjectId(null);
            this.regionTemplateRepository.insert(template1, regionTemplate);
        });

        return IdNameTypeVo.builder().id(template1.getId()).name(template1.getName()).build();
    }

    /**
     * 计算一批商品的运费
     *
     * @param items
     * @param templateId 模板id
     * @param regionId   地区id
     */
    public FreightPriceVo cacuFreightPrice(List<ProductItem> items, Long templateId, Long regionId) {
        RegionTemplate regionTemplate = this.findRegionTemplate(templateId, regionId);
        log.debug("getFreight: regionTemplate={}", regionTemplate);

        Collection<TemplateResult> ret = regionTemplate.calculate(items);

        long fee = ret.stream().mapToLong(pack -> pack.getFee()).sum();
        List<List<ProductItemVo>> packs = ret.stream().map(pack -> pack.getPack().stream()
                .map(bo -> CloneFactory.copy(new ProductItemVo(), bo)).collect(Collectors.toList()))
                .collect(Collectors.toList());
        packs = packs.stream().map(pack -> pack.stream().sorted(Comparator.comparingLong(ProductItemVo::getOrderItemId))
                .collect(Collectors.toList())).collect(Collectors.toList());
        return FreightPriceVo.builder().freightPrice(fee).pack(packs).build();
    }

    /**
     * 根据运费模板id和地区id来查找地区模板信息
     * 如果没有与rid对应的地区模板，则会继续查询rid最近的上级地区模板
     * 用于计算运费
     *
     * @param regionId 地区id
     * @return 地区运费模板
     */
    private RegionTemplate findRegionTemplate(Long templateId, Long regionId) {
        Template template = this.templateReuseService.findTemplateById(PLATFORM, templateId);
        Optional<RegionTemplate> ret = this.regionTemplateRepository.retrieveByTemplateAndRegionId(template, regionId);
        // 若没有与rid对应的地区模板，继续查找最近的上级地区模板
        if (ret.isEmpty()) {
            List<Region> pRegions = this.regionRepository.retrieveParentRegionsById(regionId);
            /*
             * 由近到远查询地区模板,只要找到一个不为空的地区模板就结束查询
             */
            for (Region r : pRegions) {
                ret = this.regionTemplateRepository.retrieveByTemplateAndRegionId(template, r.getId());
                if (ret.isPresent()) {
                    break;
                }
            }
        }
        if (ret.isPresent()) {
            RegionTemplate bo = ret.get();
            log.debug("findByTemplateIdAndRegionId: regionTemplate={}", bo);
            return bo;
        } else {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST);
        }
    }

    /**
     * 获得有效的RegionIds
     * 
     * @param regionIds
     * @return
     */
    private List<Long> getValidRegionId(List<Long> regionIds) {
        return regionIds.stream().filter(id -> {
            try {
                Region region = this.regionRepository.findById(id);
                return !Region.ABANDONED.equals(region.getStatus());
            } catch (BusinessException exception) {
                if (ReturnNo.RESOURCE_ID_NOTEXIST.equals(exception.getErrno())) {
                    return false;
                }
            }
            return false;
        }).collect(Collectors.toUnmodifiableList());
    }

    /**
     * 获取运费地区明细（件数模板）
     * 
     * @author ych
     *         created 2024/11/23
     *
     * @param shopId
     * @param id
     * @param page
     * @param pageSize
     * @return
     */
    @Transactional
    public List<PieceTemplateVo> retrievePieceTemplateById(Long shopId, Long id, Integer page, Integer pageSize) {
        log.debug("retrievePieceTemplateById: shopId = {}, id = {}", shopId, id);
        // 先获取 Template 对象，然后查询地区模板
        Template template = this.templateReuseService.findTemplateById(shopId, id);
        List<RegionTemplate> templates = this.regionTemplateRepository.retrieveByTemplate(template, page, pageSize);

        return templates.stream().map(regionTemplate -> {
            PieceTemplate pieceTemplate = (PieceTemplate) regionTemplate;
            return PieceTemplateVo.builder()
                    .id(pieceTemplate.getId())
                    .unit(pieceTemplate.getUnit())
                    .firstItem(pieceTemplate.getFirstItems())
                    .firstItemPrice(pieceTemplate.getFirstPrice())
                    .additionalItems(pieceTemplate.getAdditionalItems())
                    .additionalItemsPrice(pieceTemplate.getAdditionalPrice())
                    .regions(convertRegionsToIdName(pieceTemplate))
                    .creator(pieceTemplate.getCreator())
                    .gmtCreate(pieceTemplate.getGmtCreate() != null
                            ? pieceTemplate.getGmtCreate().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()
                            : null)
                    .gmtModified(pieceTemplate.getGmtModified() != null
                            ? pieceTemplate.getGmtModified().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()
                            : null)
                    .modifier(pieceTemplate.getModifier())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 获取运费地区明细（重量模板）
     * 
     * @author ych
     *         created 2024/11/23
     *
     * @param shopId
     * @param id
     * @param page
     * @param pageSize
     * @return
     */
    @Transactional
    public List<WeightTemplateVo> retrieveWeightTemplateById(Long shopId, Long id, Integer page, Integer pageSize) {
        log.debug("retrieveWeightTemplateById: shopId = {}, id = {}", shopId, id);
        // 先获取 Template 对象，然后查询地区模板
        Template template = this.templateReuseService.findTemplateById(shopId, id);
        List<RegionTemplate> templates = this.regionTemplateRepository.retrieveByTemplate(template, page, pageSize);

        return templates.stream().map(regionTemplate -> {
            WeightTemplate weightTemplate = (WeightTemplate) regionTemplate;
            return WeightTemplateVo.builder()
                    .id(weightTemplate.getId())
                    .unit(weightTemplate.getUnit())
                    .firstWeight(weightTemplate.getFirstWeight())
                    .firstWeightFreight(weightTemplate.getFirstWeightPrice())
                    .thresholds(weightTemplate.getThresholds())
                    .regions(convertRegionsToIdName(weightTemplate))
                    .creator(weightTemplate.getCreator())
                    .gmtCreate(weightTemplate.getGmtCreate() != null
                            ? weightTemplate.getGmtCreate().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()
                            : null)
                    .gmtModified(weightTemplate.getGmtModified() != null
                            ? weightTemplate.getGmtModified().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()
                            : null)
                    .modifier(weightTemplate.getModifier())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 将 Region 列表转换为 SimpleIdNameVo 列表
     */
    private List<SimpleIdNameVo> convertRegionsToIdName(RegionTemplate template) {
        if (template.getRegions() == null) {
            return null;
        }
        return template.getRegions().stream()
                .map(region -> SimpleIdNameVo.builder()
                        .id(region.getId())
                        .name(region.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 克隆地区模板配置 - 将源地区的计费规则应用到目标地区
     * 
     * @param shopId     店铺ID
     * @param templateId 运费模板ID
     * @param sid        源地区ID（被模仿的地区）
     * @param rid        目标地区ID（要应用新配置的地区）
     */
    @Transactional
    public void cloneRegionTemplateConfig(Long shopId, Long templateId, Long sid, Long rid) {
        log.debug("cloneRegionTemplateConfig: shopId={}, templateId={}, sid={}, rid={}",
                shopId, templateId, sid, rid);

        // 校验模板属于该店铺
        Template template = this.templateReuseService.findTemplateById(shopId, templateId);

        // 检查目标地区 rid 是否已经在该运费模板中定义过
        if (this.regionTemplateRepository.retrieveByTemplateAndRegionId(template, rid).isPresent()) {
            log.warn("cloneRegionTemplateConfig: 目标地区 {} 已经在模板 {} 中定义", rid, templateId);
            throw new BusinessException(FreightReturnNo.FREIGHT_REGIONEXIST,
                    String.format(FreightReturnNo.FREIGHT_REGIONEXIST.getMessage(), rid));
        }

        // 查找源地区 sid 对应的明细项
        RegionTemplate sourceRegionTemplate = this.regionTemplateRepository
                .retrieveByTemplateAndRegionId(template, sid)
                .orElseThrow(() -> {
                    log.warn("cloneRegionTemplateConfig: 源地区 {} 在模板 {} 中不存在", sid, templateId);
                    return new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST,
                            String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "源地区配置", sid));
                });

        log.debug("cloneRegionTemplateConfig: 找到源地区模板 {}", sourceRegionTemplate);

        // 将 rid 添加到该明细项的 regionIds 列表中
        List<Long> currentRegionIds = sourceRegionTemplate.getRegionIds();
        if (currentRegionIds == null) {
            currentRegionIds = new ArrayList<>();
        }
        List<Long> updatedRegionIds = new ArrayList<>(currentRegionIds);
        updatedRegionIds.add(rid);

        // 更新数据库
        sourceRegionTemplate.setRegionIds(updatedRegionIds);
        String key = this.regionTemplateRepository.update(template, sourceRegionTemplate);
        this.redisUtil.del(key);

        log.debug("cloneRegionTemplateConfig: 成功将地区 {} 克隆为地区 {}", sid, rid);
    }

}
