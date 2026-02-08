//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.oomall.freight.domain;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.mapper.RedisUtil;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.CloneFactory;

import cn.edu.xmu.javaee.core.util.UserContext;
import cn.edu.xmu.oomall.freight.domain.bo.divide.DivideStrategy;
import cn.edu.xmu.oomall.freight.domain.bo.divide.PackAlgorithm;
import cn.edu.xmu.oomall.freight.domain.bo.template.Template;
import cn.edu.xmu.oomall.freight.domain.template.RegionTemplateRepository;
import cn.edu.xmu.oomall.freight.infrastructure.mapper.TemplatePoMapper;

import cn.edu.xmu.oomall.freight.infrastructure.mapper.po.TemplatePo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.IDNOTEXIST;

@Repository
@Slf4j
public class TemplateRepository {
    private static final String KEY = "t%d";

    @Value("${oomall.freight.region-template.timeout}")
    private Long timeout;
    @Value("${oomall.freight.region-template.strategy}")
    private String strategy;
    @Value("${oomall.freight.region-template.algorithm}")
    private String algorithm;

    private final TemplatePoMapper templatePoMapper;

    private final RedisUtil redisUtil;

    @Lazy
    public TemplateRepository(TemplatePoMapper templatePoMapper, RegionTemplateRepository regionTemplateRepository, RegionRepository regionRepository, RedisUtil redisUtil) {
        this.templatePoMapper = templatePoMapper;
        this.redisUtil = redisUtil;
    }

    public Template build(TemplatePo po, Optional<String> redisKey) {
        Template bo = CloneFactory.copy(new Template(), po);
        redisKey.ifPresent(key -> redisUtil.set(key, bo, timeout));
        return build(bo);
    }

    public Template build(Template template){
        DivideStrategy divideStrategy;
        PackAlgorithm packAlgorithm;

        String algorithm = Objects.isNull(template.getPackAlgorithm())?this.algorithm:template.getPackAlgorithm();
        String strategy = Objects.isNull(template.getDivideStrategy())?this.strategy:template.getDivideStrategy();

        // 兼容旧数据中的shop包路径
        algorithm = algorithm.replace("cn.edu.xmu.oomall.shop.dao.bo.divide", "cn.edu.xmu.oomall.freight.domain.bo.divide");
        strategy = strategy.replace("cn.edu.xmu.oomall.shop.dao.bo.divide", "cn.edu.xmu.oomall.freight.domain.bo.divide");

        try {
            packAlgorithm = (PackAlgorithm) Class.forName(algorithm).getDeclaredConstructor().newInstance();
            log.debug("build: packAlgorithm = {}", packAlgorithm);
        } catch (Exception e) {
            log.error("build: algorithm error, message = {}", e.getMessage());
            try {
                packAlgorithm = (PackAlgorithm) Class.forName(this.algorithm).getDeclaredConstructor().newInstance();
                log.debug("build: fallback packAlgorithm = {}", packAlgorithm);
            } catch (Exception e2) {
                throw new BusinessException(ReturnNo.APPLICATION_PARAM_ERR, String.format(ReturnNo.APPLICATION_PARAM_ERR.getMessage(), "oomall.shop.region-template.algorithm"));
            }
        }

        try {
            divideStrategy = (DivideStrategy) Class.forName(strategy).getDeclaredConstructor(PackAlgorithm.class).newInstance(packAlgorithm);
            template.setStrategy(divideStrategy);
        } catch (Exception e) {
            log.error("build: strategy error, message = {}", e.getMessage());
            try {
                divideStrategy = (DivideStrategy) Class.forName(this.strategy).getDeclaredConstructor(PackAlgorithm.class).newInstance(packAlgorithm);
                template.setStrategy(divideStrategy);
                log.debug("build: fallback divideStrategy = {}", divideStrategy);
            } catch (Exception e2) {
                throw new BusinessException(ReturnNo.APPLICATION_PARAM_ERR, String.format(ReturnNo.APPLICATION_PARAM_ERR.getMessage(), "oomall.shop.region-template.strategy"));
            }
        }
        return template;
    }

    /**
     * 查询运费模板
     *
     * @param shopId
     * @param name
     * @param page
     * @param pageSize
     * @throws RuntimeException
     */
    public List<Template> retrieveTemplateByName(Long shopId, String name, Integer page, Integer pageSize) throws RuntimeException {
        Pageable pageable = PageRequest.of(page-1, pageSize);
        List<TemplatePo> pos = null;
        if(name.trim().isEmpty()) {
            pos = this.templatePoMapper.findByShopId(shopId,pageable);
        }else {
            pos = this.templatePoMapper.findByNameAndShopId(name,shopId,pageable);
        }

        return pos.stream().map(po -> CloneFactory.copy(new Template(),po)).collect(Collectors.toList());
    }

    /**
     * 新增模板
     *
     * @param template
     * @throws RuntimeException
     */
    public Template insert(Template template) throws RuntimeException {
        UserToken user = UserContext.getLoginUser();
        template.setCreator(user.getName());
        template.setGmtCreate(Instant.now());
        TemplatePo po = CloneFactory.copyNotNull(new TemplatePo(), template);
        log.debug("insertTemplate: po = {}", po);
        TemplatePo newPo = templatePoMapper.save(po);
        log.debug("insertTemplate: newPo = {}", newPo);
        template.setId(newPo.getId());
        return template;
    }

    /**
     * 通过id来查找模板
     */
    public Optional<Template> findById(Long shopId, Long id) {
        log.debug("findTemplateById: id = {}", id);
        String key = String.format(KEY, id);
        Template template = (Template) redisUtil.get(key);
        if (Objects.isNull(template)) {
            return this.templatePoMapper.findById(id).map(po -> this.build(po, Optional.ofNullable(key)));
        }else{
            return Optional.of(this.build(template));
        }
    }

    /**
     * 修改运费模板
     *
     * @param bo
     * @throws RuntimeException
     */
    public void update(Template bo) {
        log.debug("saveTemplateById: bo ={}, user = {}", bo);
        if (bo.getId().equals(null)) {
            throw new IllegalArgumentException("save: template id is null");
        }
        // 先检查记录是否存在
        if (!this.templatePoMapper.existsById(bo.getId())) {
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, String.format(ReturnNo.RESOURCE_ID_NOTEXIST.getMessage(), "运费模板", bo.getId()));
        }
        UserToken user = UserContext.getLoginUser();
        bo.setModifier(user.getName());
        bo.setGmtModified(Instant.now());
        TemplatePo oldPo = this.templatePoMapper.findById(bo.getId()).get();
        TemplatePo po = CloneFactory.copyNotNull(oldPo, bo);
        this.templatePoMapper.save(po);
        log.debug("saveTemplateById: po ={}", po);
    }


}
