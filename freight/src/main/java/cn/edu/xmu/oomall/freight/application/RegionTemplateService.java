//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.application;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.oomall.freight.domain.TemplateRepository;
import cn.edu.xmu.oomall.freight.domain.bo.Region;
import cn.edu.xmu.oomall.freight.domain.RegionRepository;
import cn.edu.xmu.oomall.freight.domain.bo.template.*;
import cn.edu.xmu.oomall.freight.domain.template.RegionTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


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
     * 管理员修改重量或件数模板明细
     * @param shopId
     * @param bo
     */
    public void updateRegionTemplate(Long shopId, RegionTemplate bo, List<Long> regionIds, Class clazz){

        Template template= this.templateReuseService.findTemplateById(shopId, bo.getTemplateId());
        if (!template.gotType().getClass().equals(clazz)){
            throw new BusinessException(ReturnNo.FREIGHT_TEMPLATENOTMATCH);
        }

        List<Long> ids = getValidRegionId(regionIds);
        bo.setRegionIds(ids);
        String key = this.regionTemplateRepository.update(template, bo);
        this.redisUtil.del(key);
    }

    /**
     * 管理员定义重量或件数模板明细
     * @param shopId
     * @param regionTemplate
     */
    public void insertRegionTemplate(Long shopId, RegionTemplate regionTemplate, List<Long> regionIds, Class clazz){
        log.debug("insertRegionTemplate: regionTemplate={}",regionTemplate);
        List<Long> ids = getValidRegionId(regionIds);
        regionTemplate.setRegionIds(ids);
        Template template = this.templateReuseService.findTemplateById(shopId, regionTemplate.getTemplateId());
        this.regionTemplateRepository.insert(template, regionTemplate);
    }

    /**
     * 管理员删除地区模板
     * @param shopId
     * @param id  模板id
     * @param rid 地区id
     */

    public void deleteRegionTemplate(Long shopId,Long id,Long rid){
        Template template = this.templateReuseService.findTemplateById(shopId,id);
        log.debug("deleteRegionTemplate-template:{}",template);
        regionTemplateRepository.delRegionByTemplateIdAndRegionId(template,rid);
    }

    /**
     * 店家或管理员查询运费模板下属所有地区模板明细
     * @param shopId 商铺id
     * @param templateId 模板id
     * @param page
     * @param pageSize
     */
    public List<RegionTemplate> retrieveRegionTemplateById(Long shopId, Long templateId, Integer page, Integer pageSize){
        Template template= this.templateReuseService.findTemplateById(shopId, templateId);
        return this.regionTemplateRepository.retrieveByTemplate(template, page, pageSize);
    }

    /**
     * 克隆模板时，其关联的运费模板也需要克隆
     * @param id
     * @param shopId
     * @param user
     */
    public IdNameTypeVo cloneTemplate(Long id, Long shopId, UserToken user) {

        Template template = this.templateReuseService.findTemplateById(shopId,id);

        //克隆template
        template.setId(null);
        template.setDefaultModel((byte) 0);
        Template template1 = this.templateRepository.insert(template,user);

        //按template将所有关联的regionTemplate取出，将其id和objectId设为0重新插入数据库
        this.regionTemplateRepository.retrieveByTemplate(template).stream().forEach(regionTemplate -> {
            regionTemplate.setTemplateId(template1.getId());
            regionTemplate.setObjectId(null);
            this.regionTemplateRepository.insert(template1, regionTemplate);
        });

        return IdNameTypeVo.builder().id(template1.getId()).name(template1.getName()).build();
    }

    /**
     * 获得有效的RegionIds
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

}
